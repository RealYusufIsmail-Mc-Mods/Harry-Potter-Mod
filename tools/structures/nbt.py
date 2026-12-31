"""The part of the NBT format that structure templates use."""

import gzip
import struct


class Byte(int):
    pass


class Float(float):
    pass


def _tag(value):
    if isinstance(value, Byte):
        return 1
    if isinstance(value, int):
        return 3
    if isinstance(value, Float):
        return 5
    if isinstance(value, float):
        return 6
    if isinstance(value, str):
        return 8
    if isinstance(value, list):
        return 9
    if isinstance(value, dict):
        return 10
    raise TypeError(type(value).__name__)


def _string(value):
    raw = value.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def _payload(value):
    tag = _tag(value)
    if tag == 1:
        return struct.pack(">b", value)
    if tag == 3:
        return struct.pack(">i", value)
    if tag == 5:
        return struct.pack(">f", value)
    if tag == 6:
        return struct.pack(">d", value)
    if tag == 8:
        return _string(value)
    if tag == 9:
        inner = _tag(value[0]) if value else 0
        if any(_tag(item) != inner for item in value):
            raise TypeError("a list holds one type")
        return struct.pack(">bi", inner, len(value)) + b"".join(_payload(item) for item in value)
    body = b"".join(struct.pack(">b", _tag(item)) + _string(key) + _payload(item) for key, item in value.items())
    return body + b"\0"


def dumps(root):
    """A gzipped compound with no name. The gzip time is 0 and the system unknown, so every Python writes the same."""
    out = gzip.compress(b"\x0a\x00\x00" + _payload(root), 9, mtime=0)
    return out[:9] + b"\xff" + out[10:]


def loads(content):
    data = gzip.decompress(content)
    at = 0

    def number(pattern):
        nonlocal at
        value = struct.unpack_from(pattern, data, at)[0]
        at += struct.calcsize(pattern)
        return value

    def string():
        nonlocal at
        size = number(">H")
        at += size
        return data[at - size:at].decode("utf-8")

    def payload(tag):
        if tag == 1:
            return Byte(number(">b"))
        if tag == 2:
            return number(">h")
        if tag == 3:
            return number(">i")
        if tag == 4:
            return number(">q")
        if tag == 5:
            return Float(number(">f"))
        if tag == 6:
            return number(">d")
        if tag == 8:
            return string()
        if tag == 9:
            inner, size = number(">b"), number(">i")
            return [payload(inner) for _ in range(size)]
        if tag == 10:
            out = {}
            while (inner := number(">b")) != 0:
                key = string()
                out[key] = payload(inner)
            return out
        if tag in (11, 12):
            return [number(">i" if tag == 11 else ">q") for _ in range(number(">i"))]
        raise ValueError(f"unknown tag {tag}")

    tag = number(">b")
    string()
    return payload(tag)
