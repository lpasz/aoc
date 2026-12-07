from z3 import Real, Solver, sat
import re

s = Solver()


def x(name):
    return Real(f"{name}_x")


def y(name):
    return Real(f"{name}_y")


def solve(path):
    with open(path) as content:
        for line in content.read().splitlines():
            line = line.strip()
            if m := re.fullmatch(r"(\w+) is at (\d+),(\d+)", line):
                w, px, py = m.groups()
                s.add(x(w) == int(px), y(w) == int(py))
            elif m := re.fullmatch(r"(\w+) is ([+-]\d+),([+-]\d+) from (\w+)", line):
                w, vx, vy, a = m.groups()
                s.add(
                    x(w) == x(a) + int(vx),
                    y(w) == y(a) + int(vy),
                )
            elif m := re.fullmatch(r"(\w+) is between (\w+) and (\w+)", line):
                w, a, b = m.groups()
                s.add(2 * x(w) == x(a) + x(b), 2 * y(w) == y(a) + y(b))
    assert s.check() == sat
    model = s.model()
    return model[x("X")].as_long(), model[y("X")].as_long()


x, y = solve("assets/aoc26/day07/input.txt")
print(f"part2: {x},{y}")
assert (10536, 10339) == (x, y)
