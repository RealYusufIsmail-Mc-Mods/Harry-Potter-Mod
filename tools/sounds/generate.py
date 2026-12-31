#!/usr/bin/env python3
"""Write the mod's own spell sounds.

purpose: every sound is made here from sine waves and noise, so nobody else owns any of it.
inputs:  none. Needs numpy and soundfile.
output:  common/src/main/resources/assets/harrypottermod/sounds/<name>.ogg, mono
example: uv run --with numpy --with soundfile python tools/sounds/generate.py
"""

from pathlib import Path

import numpy as np
import soundfile

ROOT = Path(__file__).resolve().parents[2]
SOUNDS = ROOT / "common/src/main/resources/assets/harrypottermod/sounds"
RATE = 44100


def times(seconds):
    return np.arange(int(seconds * RATE)) / RATE


def swept(freq):
    return np.sin(2 * np.pi * np.cumsum(freq) / RATE)


def band(noise, low, high):
    spectrum = np.fft.rfft(noise)
    freqs = np.fft.rfftfreq(len(noise), 1 / RATE)
    edge = 1 / (1 + (low / np.maximum(freqs, 1)) ** 6) / (1 + (freqs / high) ** 6)
    return np.fft.irfft(spectrum * edge, len(noise))


def bell(t, start, freq, decay):
    since = np.maximum(t - start, 0)
    tone = sum(level * np.sin(2 * np.pi * freq * ratio * since) * np.exp(-since * decay * ratio)
               for ratio, level in ((1, 1), (2.01, 0.45), (2.99, 0.22), (4.2, 0.1)))
    return tone * np.clip(since / 0.004, 0, 1)


def echo(sound, delay, level, repeats):
    out = sound.copy()
    step = int(delay * RATE)
    for i in range(1, repeats + 1):
        out[step * i:] += sound[:-step * i] * level ** i
    return out


def finish(sound, peak):
    fade = int(0.03 * RATE)
    sound[-fade:] *= np.linspace(1, 0, fade)
    return sound / np.abs(sound).max() * peak


def lumos(rng):
    t = times(1.3)
    breath = band(rng.standard_normal(len(t)), 1800, 7000) * np.exp(-((t - 0.16) / 0.1) ** 2)
    hum = swept(330 + 220 * np.clip(t / 0.3, 0, 1)) * np.clip(t / 0.2, 0, 1) * np.exp(-t * 3.2)
    chime = sum(bell(t, 0.1 + 0.055 * i, freq, 4.5) for i, freq in enumerate((1318.5, 1760, 2217.5, 2637)))
    return finish(echo(0.5 * breath + 0.22 * hum + 0.3 * chime, 0.11, 0.35, 3), 0.42)


def nox(rng):
    t = times(0.9)
    breath = band(rng.standard_normal(len(t)), 500, 3500) * np.clip(t / 0.03, 0, 1) * np.exp(-t * 9)
    hum = swept(620 * np.exp(-t * 2.2) + 110) * np.clip(t / 0.02, 0, 1) * np.exp(-t * 5)
    chime = sum(bell(t, 0.05 * i, freq, 8) for i, freq in enumerate((1760, 1318.5, 880)))
    return finish(0.7 * breath + 0.35 * hum + 0.16 * chime, 0.36)


def crackle(rng, count, start, length, size):
    out = np.zeros(size)
    for at in np.sort(rng.uniform(start, start + length, count)):
        width = int(rng.uniform(0.003, 0.012) * RATE)
        first = int(at * RATE)
        burst = rng.standard_normal(width) * np.exp(-np.linspace(0, 6, width)) * rng.uniform(0.3, 1)
        out[first:first + width] += burst[:max(0, size - first)]
    return out


def avada_kedavra(rng):
    t = times(1.9)
    rush = band(rng.standard_normal(len(t)), 250, 2600)
    rush *= np.clip(t / 0.28, 0, 1) ** 2 * np.exp(-np.maximum(t - 0.3, 0) * 3.4)
    drone = (swept(74 + 30 * np.exp(-t * 3)) + 0.7 * swept(78.5 + 30 * np.exp(-t * 3)))
    drone *= np.clip(t / 0.08, 0, 1) * np.exp(-t * 1.9)
    wail = swept(980 * np.exp(-t * 1.5) + 180) * swept(np.full(len(t), 37.0))
    wail *= np.clip(t / 0.2, 0, 1) * np.exp(-t * 3)
    sparks = band(crackle(rng, 60, 0.2, 0.9, len(t)), 900, 9000)
    return finish(np.tanh(1.5 * (0.9 * rush + 0.42 * drone + 0.25 * wail + 0.5 * sparks)), 0.75)


def avada_kedavra_hit(rng):
    t = times(1.2)
    thud = swept(150 * np.exp(-t * 9) + 42) * np.exp(-t * 5)
    blast = band(rng.standard_normal(len(t)), 120, 1800) * np.exp(-t * 11)
    sparks = band(crackle(rng, 40, 0.02, 0.5, len(t)), 1200, 9000) * np.exp(-t * 3)
    return finish(np.tanh(1.4 * (0.9 * thud + 0.8 * blast + 0.5 * sparks)), 0.75)


ALL = {"lumos": lumos, "nox": nox, "avada_kedavra": avada_kedavra, "avada_kedavra_hit": avada_kedavra_hit}


def main():
    SOUNDS.mkdir(parents=True, exist_ok=True)
    for seed, (name, make) in enumerate(ALL.items()):
        soundfile.write(SOUNDS / f"{name}.ogg", make(np.random.default_rng(seed)), RATE, format="OGG", subtype="VORBIS")
    print(f"{len(ALL)} sounds in {SOUNDS}")


if __name__ == "__main__":
    main()
