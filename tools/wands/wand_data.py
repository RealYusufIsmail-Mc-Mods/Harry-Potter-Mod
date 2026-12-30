"""The wands, as data. See docs/wands.md for what each field means."""

PLAIN, GROOVE, CREST = "plain", "groove", "crest"

PHOENIX = {
    "id": "phoenix_wand",
    "seed": 31,
    "grip_centre": 3.1,
    # where the knife-cut shaft and the rounded tip begin
    "shaft": 5.9,
    "tip": 13.7,
    # a spiral carved into the grip: where, how far off centre, turns for each unit, how dark the groove is
    "twist": {"from": 1.25, "to": 5.0, "offset": 0.085, "rate": 0.95, "groove": 0.4},
    # position, width, x offset, z offset, carving
    "rings": [
        (0.00, 0.44, 0.00, 0.00, PLAIN),
        (0.12, 0.84, 0.00, 0.00, PLAIN),
        (0.30, 1.10, 0.00, 0.00, PLAIN),
        (0.52, 1.22, 0.00, 0.00, CREST),
        (0.76, 1.12, 0.00, 0.00, PLAIN),
        (0.98, 0.86, 0.00, 0.00, GROOVE),
        (1.18, 0.92, 0.00, 0.00, PLAIN),
        (1.50, 1.06, 0.00, 0.00, PLAIN),
        (2.60, 1.12, 0.00, 0.00, PLAIN),
        (3.80, 1.06, 0.00, 0.00, PLAIN),
        (4.80, 0.90, 0.00, 0.00, PLAIN),
        (5.02, 0.84, 0.00, 0.00, GROOVE),
        (5.18, 1.10, 0.00, 0.00, CREST),
        (5.46, 1.10, 0.00, 0.00, PLAIN),
        (5.56, 0.86, 0.00, 0.00, GROOVE),
        (5.74, 0.94, 0.00, 0.00, CREST),
        (5.92, 0.80, 0.00, 0.00, PLAIN),
        (6.80, 0.76, 0.02, 0.00, PLAIN),
        (7.50, 0.72, 0.05, 0.00, PLAIN),
        (8.80, 0.67, 0.12, -0.01, PLAIN),
        (9.10, 0.75, 0.15, -0.02, PLAIN),
        (9.35, 0.77, 0.17, -0.02, PLAIN),
        (9.65, 0.64, 0.16, -0.01, PLAIN),
        (10.30, 0.60, 0.15, 0.00, PLAIN),
        (11.00, 0.56, 0.13, 0.00, PLAIN),
        (11.70, 0.52, 0.09, 0.00, PLAIN),
        (12.40, 0.48, 0.04, 0.00, PLAIN),
        (13.10, 0.44, -0.02, 0.00, PLAIN),
        (13.70, 0.41, -0.07, 0.00, PLAIN),
        (14.50, 0.38, -0.12, 0.00, PLAIN),
        (14.80, 0.35, -0.15, 0.00, PLAIN),
        (14.92, 0.28, -0.16, 0.00, PLAIN),
        (15.00, 0.16, -0.16, 0.00, PLAIN),
    ],
    "wood": [
        (0.00, (44, 17, 12)),
        (0.28, (80, 34, 21)),
        (0.50, (122, 58, 33)),
        (0.68, (154, 82, 46)),
        (0.84, (178, 108, 63)),
        (1.00, (206, 145, 92)),
    ],
    "grain": {
        "lines": 5,
        "wander": 0.75,
        "depth": 0.36,
        "drift": 0.08,
        "pores": 40,
        "scratches": 14,
        # around (0 to 1), position, size
        "knots": [(0.04, 9.22, 0.36), (0.52, 9.35, 0.30), (0.30, 2.60, 0.20), (0.80, 11.9, 0.14)],
    },
}

WANDS = [PHOENIX]
