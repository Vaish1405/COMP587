"""MyThermo command-line thermostat used by the ProcessBuilder test project."""
import argparse
import json
import os
import re
import shlex
import sys
from pathlib import Path

DEFAULTS = {"rmin": 69, "rmax": 73, "tmpr": None, "tstart": None, "tend": None}


def state_path():
    return Path(os.environ.get("MYTHERMO_STATE_FILE", ".mythermo-state.json"))


class MyThermo:
    def __init__(self):
        self.__dict__.update(DEFAULTS)
        self.loaded = False
        try:
            data = json.loads(state_path().read_text(encoding="utf-8"))
            if set(DEFAULTS).issubset(data):
                self.__dict__.update({key: data[key] for key in DEFAULTS})
                self.loaded = True
        except (OSError, ValueError, TypeError):
            pass

    def save(self):
        path = state_path()
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps({key: getattr(self, key) for key in DEFAULTS}), encoding="utf-8")

    def set_range(self, rmin, rmax):
        self.rmin, self.rmax = rmin, rmax
        self.tmpr = self.tstart = self.tend = None
        self.save()
        print(f"Range {rmin} - {rmax} is set till you decide to reset")

    def set_temperature(self, tmpr, tstart, tend=None):
        self.tmpr, self.tstart, self.tend = tmpr, tstart, tend
        self.rmin = self.rmax = None
        self.save()
        end = f" till {tend}" if tend else ""
        print(f"The temperature is set to {tmpr} starting {tstart}{end}")
        print("To cancel this setting, use the --reset command.")

    def reset(self):
        self.__dict__.update(DEFAULTS)
        self.save()
        print("The values are reset to defaults 69, 73")

    def show(self):
        if self.tmpr is not None:
            end = f" till {self.tend}" if self.tend else ""
            print(f"Current scheduled temperature: {self.tmpr} starting {self.tstart}{end}")
        else:
            print(f"Current range: {self.rmin} - {self.rmax}")


def build_parser():
    parser = argparse.ArgumentParser(description="MyThermo Command Line Thermostat")
    parser.add_argument("-rmin", type=int, help="minimum range temperature (62-78)")
    parser.add_argument("-rmax", type=int, help="maximum range temperature (62-78)")
    parser.add_argument("-tmpr", type=int, help="specific temperature to schedule (62-78)")
    parser.add_argument("-tstart", help="schedule start time in HH:MM")
    parser.add_argument("-tend", help="optional schedule end time in HH:MM")
    parser.add_argument("--reset", action="store_true", help="restore defaults and cancel a schedule")
    parser.add_argument("--show", action="store_true", help="display the saved thermostat setting")
    parser.add_argument("--interactive", action="store_true", help="interactive mode; press Ctrl+C to exit")
    parser.epilog = "Examples: -rmin 65 -rmax 75; -tmpr 70 -tstart 08:00"
    return parser


def valid_time(value):
    return bool(re.fullmatch(r"[0-9]{2}:[0-9]{2}", value)) and 0 <= int(value[:2]) < 24 and 0 <= int(value[3:]) < 60


def execute(args, parser):
    thermo = MyThermo()
    if args.reset:
        thermo.reset()
    elif args.show:
        thermo.show()
    elif args.tmpr is not None:
        if args.tstart is None:
            parser.error("Start time is required for setting a specific temperature. Please supply the value in the format HH:MM and run again.")
        if not 62 <= args.tmpr <= 78:
            parser.error("Temperature must be between 62 and 78.")
        if not valid_time(args.tstart) or (args.tend and not valid_time(args.tend)):
            parser.error("Invalid time format. Use HH:MM.")
        thermo.set_temperature(args.tmpr, args.tstart, args.tend)
    elif args.rmin is not None or args.rmax is not None:
        rmin = 69 if args.rmin is None else args.rmin
        rmax = 73 if args.rmax is None else args.rmax
        if not (62 <= rmin <= 78 and 62 <= rmax <= 78):
            parser.error("Range must be between 62 and 78.")
        if rmin > rmax:
            parser.error("Invalid range: minimum temperature cannot be greater than maximum temperature.")
        thermo.set_range(rmin, rmax)
    elif args.tstart is not None or args.tend is not None:
        parser.error("A specific temperature (-tmpr) is required when providing start or end times.")
    else:
        # Viewing is non-destructive: do not overwrite a saved setting on startup.
        thermo.show()


def interactive(parser):
    print("Interactive MyThermo. Enter a normal command (for example: -rmin 65 -rmax 75). Press Ctrl+C to exit.")
    while True:
        try:
            line = input("mythermo> ").strip()
        except (KeyboardInterrupt, EOFError):
            print("\nMyThermo exited.")
            return
        if not line:
            continue
        if line in ("?", "help", "--help", "-h"):
            parser.print_help()
            continue
        try:
            args = parser.parse_args(shlex.split(line))
            if args.interactive:
                print("Already in interactive mode. Press Ctrl+C to exit.")
            else:
                execute(args, parser)
        except SystemExit:
            # argparse has already shown a concise error; keep the session usable.
            continue


def main(argv=None):
    argv = list(sys.argv[1:] if argv is None else argv)
    parser = build_parser()
    if argv == ["?"]:
        parser.print_help()
        return
    args = parser.parse_args(argv)
    if args.interactive:
        interactive(parser)
    else:
        execute(args, parser)


if __name__ == "__main__":
    main()
