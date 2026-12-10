import argparse
from datetime import datetime
import re

class MyThermo:
    def __init__(self):
        self.rmin = 69
        self.rmax = 73
        self.tmpr = None
        self.tstart = None
        self.tend = None

    def set_range(self, rmin, rmax):
        self.rmin = rmin
        self.rmax = rmax
        print(f"Range {self.rmin} - {self.rmax} is set till you decide to reset")

    def set_temperature(self, tmpr, tstart, tend=None):
        self.tmpr = tmpr
        self.tstart = tstart
        self.tend = tend
        self.rmin = self.rmax = None

        tend_str = f" till {self.tend}" if self.tend else ""

        print(f"The temperature is set to {self.tmpr} starting {self.tstart}{tend_str}")

        # BUG-005: Provide cancellation guidance.
        print("To cancel this setting, use the --reset command.")

    def reset(self):
        self.rmin = 69
        self.rmax = 73
        self.tmpr = None
        self.tstart = None
        self.tend = None
        print(f"The values are reset to defaults {self.rmin}, {self.rmax}")

    def get_active_setting(self, current_time):
        """
        Evaluate the active thermostat setting at a simulated time.

        Returns:
            ("range", minimum, maximum)
            or
            ("specific", temperature)
        """

        # No scheduled temperature is configured.
        if self.tmpr is None or self.tstart is None:
            return ("range", self.rmin, self.rmax)

        # Compare time-of-day values rather than calendar dates.
        now = current_time.time()
        start = self.tstart.time()

        # Schedule without an end time.
        if self.tend is None:
            active = now >= start

        else:
            end = self.tend.time()

            # Equal start and end represent an empty interval.
            if start == end:
                active = False

            # Standard schedule within the same day.
            elif start < end:
                active = start <= now < end

            # Overnight schedule crossing midnight.
            else:
                active = now >= start or now < end

        # Return the scheduled temperature when active.
        if active:
            return ("specific", self.tmpr)

        # Otherwise, return the default temperature range.
        return ("range", 69, 73)

def main():
    parser = argparse.ArgumentParser(description="MyThermo Command Line Thermostat")
    parser.add_argument("-rmin", type=int, help="Minimum range temperature")
    parser.add_argument("-rmax", type=int, help="Maximum range temperature")
    parser.add_argument("-tmpr", type=int, help="Set specific temperature")
    parser.add_argument("-tstart", help="Start time for temperature setting")
    parser.add_argument("-tend", help="End time for temperature setting")
    parser.add_argument("--reset", action="store_true", help="Reset to default settings")

    args = parser.parse_args()

    thermo = MyThermo()

    if args.reset:
        thermo.reset()
    elif args.tmpr is not None:
        if args.tstart is None:
            parser.error("Start time is required for setting a specific temperature. Please supply the value in the format HH:MM and run again.")

        if not 62 <= args.tmpr <= 78:
            parser.error("Temperature must be between 62 and 78.")

        try:
            # Validate the exact HH:MM format.
            if not re.fullmatch(r"[0-9]{2}:[0-9]{2}", args.tstart):
                raise ValueError("Invalid start time format")

            if args.tend is not None:
                if not re.fullmatch(r"[0-9]{2}:[0-9]{2}", args.tend):
                    raise ValueError("Invalid end time format")

            # Validate that the values represent actual times.
            tstart = datetime.strptime(args.tstart, "%H:%M")
            tend = datetime.strptime(args.tend, "%H:%M") if args.tend is not None else None

            thermo.set_temperature(args.tmpr, tstart, tend)

        except ValueError:
            parser.error("Invalid time format. Use HH:MM.")
    elif args.rmin is not None or args.rmax is not None:
        rmin = args.rmin if args.rmin is not None else 69
        rmax = args.rmax if args.rmax is not None else 73

        if 62 <= rmin <= 78 and 62 <= rmax <= 78:
            if rmin > rmax:
                parser.error(
                    "Invalid range: minimum temperature cannot "
                    "be greater than maximum temperature."
                )

            thermo.set_range(rmin, rmax)
        else:
            parser.error("Range must be between 62 and 78.")
    else:
        #BUG-006: Apply defaults when no arguments are provided.
        if args.tstart is None and args.tend is None:
            thermo.set_range(69, 73)
        else:
            parser.error(
                "A specific temperature (-tmpr) is required "
                "when providing start or end times."
            )

if __name__ == "__main__":
    main()