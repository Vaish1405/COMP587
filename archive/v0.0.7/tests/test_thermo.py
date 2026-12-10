"""Functional regression suite, revision 1.0; scenario IDs match README.md."""
import re
import subprocess
import sys
from datetime import datetime
from pathlib import Path

import pytest

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / 'application' / 'MyThermo.py'
sys.path.insert(0, str(APP.parent))
from MyThermo import MyThermo


def cli(*args):
    return subprocess.run([sys.executable, str(APP), *map(str, args)],
                          capture_output=True, text=True, timeout=10, cwd=ROOT)


def success(result):
    assert result.returncode == 0, result.stderr


def rejected(result, *terms):
    assert result.returncode != 0, f'Unexpected success: {result.stdout}'
    message = (result.stdout + result.stderr).lower()
    for term in terms:
        assert term.lower() in message, message


def range_ok(*args, low, high):
    result = cli(*args)
    success(result)
    assert f'Range {low} - {high} is set till you decide to reset' in result.stdout


def defaults(t):
    assert (t.rmin, t.rmax, t.tmpr, t.tstart, t.tend) == (69, 73, None, None, None)


# US1: Temperature range

def test_F01_default_range():
    t = MyThermo()
    assert (t.rmin, t.rmax) == (69, 73)


def test_F02_no_arguments():
    # US1-AC2: Default temperature range.
    result = cli()

    assert result.returncode == 0

    assert (
        "Range 69 - 73 is set till you decide to reset"
        in result.stdout
    )


def test_F03_valid_range():
    range_ok('-rmin', 65, '-rmax', 75, low=65, high=75)


def test_F04_stored_range():
    t = MyThermo()
    t.set_range(65, 75)
    assert (t.rmin, t.rmax) == (65, 75)


@pytest.mark.parametrize('low,high', [(62,73),(69,78),(62,78)])
def test_F05_valid_boundaries(low, high):
    range_ok('-rmin', low, '-rmax', high, low=low, high=high)


@pytest.mark.parametrize('low,high', [(61,75),(65,79)])
def test_F06_outside_boundaries(low, high):
    rejected(cli('-rmin', low, '-rmax', high), 'range', '62', '78')


@pytest.mark.parametrize('low,high', [(79,75),(65,61)])
def test_F07_opposite_endpoint_violations(low, high):
    rejected(cli('-rmin', low, '-rmax', high), 'range', '62', '78')


@pytest.mark.parametrize('flag', ['-rmin','-rmax'])
def test_F08_noninteger_range(flag):
    rejected(cli(flag, 'abc'), flag, 'abc')


@pytest.mark.assumption
@pytest.mark.parametrize('flag,value,low,high', [('-rmin',65,65,73),('-rmax',75,69,75)])
def test_F09_partial_range(flag,value,low,high):
    range_ok(flag, value, low=low, high=high)


@pytest.mark.assumption
def test_F10_reversed_range():
    rejected(cli('-rmin',75,'-rmax',65), 'range')


@pytest.mark.assumption
def test_F11_equal_range():
    range_ok('-rmin',70,'-rmax',70,low=70,high=70)


# US2: Specific temperature and time

def test_F12_valid_schedule():
    result = cli('-tmpr',70,'-tstart','08:00','-tend','18:00')
    success(result)
    for value in ('70','08:00','18:00'):
        assert value in result.stdout


def test_F13_optional_end():
    result = cli('-tmpr',70,'-tstart','08:00')
    success(result)
    assert '70' in result.stdout and '08:00' in result.stdout


def test_F14_stored_schedule():
    t = MyThermo()
    start, end = datetime.strptime('08:00','%H:%M'), datetime.strptime('18:00','%H:%M')
    t.set_temperature(70,start,end)
    assert (t.tmpr,t.tstart,t.tend,t.rmin,t.rmax) == (70,start,end,None,None)


def test_F15_stored_schedule_without_end():
    t = MyThermo()
    start = datetime.strptime('08:00','%H:%M')
    t.set_temperature(70,start)
    assert (t.tmpr,t.tstart,t.tend,t.rmin,t.rmax) == (70,start,None,None,None)


def test_F16_missing_start():
    result = cli('-tmpr',70)
    rejected(result, 'Start time is required for setting a specific temperature. Please supply the value in the format HH:MM and run again.')


@pytest.mark.parametrize('time', ['25:00','08:60','abc'])
def test_F17_invalid_start(time):
    rejected(cli('-tmpr',70,'-tstart',time), 'HH:MM')


@pytest.mark.parametrize('time', ['25:00','18:99','abc'])
def test_F18_invalid_end(time):
    rejected(cli('-tmpr',70,'-tstart','08:00','-tend',time), 'HH:MM')


@pytest.mark.parametrize('time', ['00:00','23:59'])
def test_F19_time_boundaries(time):
    success(cli('-tmpr',70,'-tstart',time))


@pytest.mark.assumption
@pytest.mark.parametrize('args', [('-tstart','8:0'),('-tstart','08:00','-tend','8:0')])
def test_F20_strict_time_format(args):
    rejected(cli('-tmpr',70,*args), 'HH:MM')


def test_F21_noninteger_temperature():
    rejected(cli('-tmpr','abc','-tstart','08:00'), '-tmpr','abc')


@pytest.mark.assumption
@pytest.mark.parametrize('temp', [61,79])
def test_F22_specific_temperature_outside_limits(temp):
    rejected(cli('-tmpr',temp,'-tstart','08:00'), 'temperature')


@pytest.mark.assumption
@pytest.mark.parametrize('temp', [62,78])
def test_F23_specific_temperature_boundaries(temp):
    success(cli('-tmpr',temp,'-tstart','08:00'))


def test_F24_cancellation_option():
    result = cli('-tmpr',70,'-tstart','08:00','-tend','18:00')
    success(result)
    # Provisional wording check; actual cancellation mechanism is unspecified.
    assert re.search(r'\b(cancel\w*|reset\w*)\b', result.stdout, re.I), result.stdout


# ==========================================================
# F25: Scheduled temperature operation
# US2-AC2: Verify active temperature at simulated times.
# ==========================================================

@pytest.mark.parametrize("current_time, expected", [
    ("07:59", ("range", 69, 73)),
    ("08:00", ("specific", 70)),
    ("12:00", ("specific", 70)),
    ("17:59", ("specific", 70)),
    ("18:00", ("range", 69, 73)),
    ("18:01", ("range", 69, 73)),
])
def test_F25_scheduled_operation(current_time, expected):
    thermo = MyThermo()

    thermo.set_temperature(
        70,
        datetime.strptime("08:00", "%H:%M"),
        datetime.strptime("18:00", "%H:%M")
    )

    now = datetime.strptime(current_time, "%H:%M")

    assert thermo.get_active_setting(now) == expected


@pytest.mark.parametrize("current_time, expected", [
    ("07:59", ("range", 69, 73)),
    ("08:00", ("specific", 70)),
    ("23:59", ("specific", 70)),
])
def test_F25_optional_end_time(current_time, expected):
    thermo = MyThermo()

    thermo.set_temperature(
        70,
        datetime.strptime("08:00", "%H:%M")
    )

    now = datetime.strptime(current_time, "%H:%M")

    assert thermo.get_active_setting(now) == expected


@pytest.mark.parametrize("current_time, expected", [
    ("21:59", ("range", 69, 73)),
    ("22:00", ("specific", 70)),
    ("23:59", ("specific", 70)),
    ("00:00", ("specific", 70)),
    ("05:59", ("specific", 70)),
    ("06:00", ("range", 69, 73)),
])
def test_F25_overnight_schedule(current_time, expected):
    thermo = MyThermo()

    thermo.set_temperature(
        70,
        datetime.strptime("22:00", "%H:%M"),
        datetime.strptime("06:00", "%H:%M")
    )

    now = datetime.strptime(current_time, "%H:%M")

    assert thermo.get_active_setting(now) == expected


@pytest.mark.parametrize("current_time", [
    "07:59",
    "08:00",
    "08:01",
])
def test_F25_equal_start_end(current_time):
    thermo = MyThermo()

    thermo.set_temperature(
        70,
        datetime.strptime("08:00", "%H:%M"),
        datetime.strptime("08:00", "%H:%M")
    )

    now = datetime.strptime(current_time, "%H:%M")

    assert thermo.get_active_setting(now) == ("range", 69, 73)


def test_F25_default_setting():
    thermo = MyThermo()

    now = datetime.strptime("12:00", "%H:%M")

    assert thermo.get_active_setting(now) == ("range", 69, 73)


def test_F25_custom_range():
    thermo = MyThermo()

    thermo.set_range(65, 75)

    now = datetime.strptime("12:00", "%H:%M")

    assert thermo.get_active_setting(now) == ("range", 65, 75)


def test_F25_reset_cancels_schedule():
    thermo = MyThermo()

    thermo.set_temperature(
        70,
        datetime.strptime("08:00", "%H:%M"),
        datetime.strptime("18:00", "%H:%M")
    )

    now = datetime.strptime("12:00", "%H:%M")

    # Confirm that the schedule is active before reset.
    assert thermo.get_active_setting(now) == ("specific", 70)

    thermo.reset()

    # Confirm that reset cancels the active schedule.
    assert thermo.get_active_setting(now) == ("range", 69, 73)

# US3: Reset

def test_F26_reset_confirmation():
    result = cli('--reset')
    success(result)
    assert 'reset' in result.stdout.lower()
    assert '69' in result.stdout and '73' in result.stdout


def test_F27_reset_after_range():
    t = MyThermo()
    t.set_range(65,75)
    t.reset()
    defaults(t)


def test_F28_reset_after_schedule():
    t = MyThermo()
    t.set_temperature(70,datetime.strptime('08:00','%H:%M'),datetime.strptime('18:00','%H:%M'))
    t.reset()
    defaults(t)


def test_F29_repeated_reset():
    t = MyThermo()
    t.set_range(65,75)
    t.reset()
    defaults(t)
    t.reset()
    defaults(t)
