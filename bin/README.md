# AdventOfCode2026

## Create a puzzle package

Set `YEAR` (currently `2026`) and `DAY` in `library/GetPuzzle.java`, then run this
from the repository root:

```sh
java library/GetPuzzle.java
```

To compile first, run `javac library/GetPuzzle.java` and then `java library.GetPuzzle`.
Do not pass the day to `javac`; it accepts source files and compiler options, not
program arguments. The generator uses the `YEAR` and `DAY` constants.

This creates the corresponding `dayN/` folder and starter classes `DayN.java` and
`DayN_2.java`, following the Day 1 structure with
`List<String> dataArray = FileOpener.streamOpener(N, true)`, a loop that prints
each input line, and a print of the complete list. Both classes include runtime
measurement. The generator also downloads the first example code block from the
part-one puzzle description into `dayN/input_test.txt`. Missing or empty test files
are filled automatically; existing nonempty files are preserved. You can edit the
test input to use a different example. Change `true` to `false` in a starter to
read the downloaded `dayN/input.txt`.

## Download your puzzle input

Log in to [Advent of Code](https://adventofcode.com/) in your browser. In the
browser's developer tools, find the `session` cookie for `adventofcode.com` and
copy its value (without the `session=` prefix).

Save the cookie value in `library/.env` using this key:

```dotenv
AOC_SESSION_TOKEN=your-session-cookie-value
```

The `.env` file is ignored by Git. Run `java library/GetPuzzle.java` from the
repository root; the generator reads `library/.env` automatically. Environment
variables `AOC_SESSION_TOKEN` and `AOC_SESSION` are also supported and take
precedence over the file.

The generator requests `https://adventofcode.com/YEAR/day/DAY/input` and saves it
as `dayN/input.txt`. It skips the request when that file already exists. The example
comes from the public puzzle page and does not require the cookie. Without a
session cookie, the generator creates the starter classes, downloads the example,
and skips the personal input download. Failed downloads do not create `input.txt`.
If the puzzle description has no example code block, it leaves an empty test file
for you to fill manually.
