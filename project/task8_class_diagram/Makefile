.PHONY: all diagrams report check clean

DOT_SOURCES := $(wildcard assets/*.dot)
DIAGRAMS := $(DOT_SOURCES:.dot=.pdf) $(DOT_SOURCES:.dot=.svg)

all: report

diagrams: $(DIAGRAMS)

assets/%.pdf: assets/%.dot
	dot -Tpdf "$<" -o "$@"

assets/%.svg: assets/%.dot
	dot -Tsvg "$<" -o "$@"

report: report.pdf

report.pdf: report.md $(DOT_SOURCES:.dot=.pdf)
	pandoc report.md --pdf-engine=xelatex -o report.pdf

check: report.pdf
	qpdf --check report.pdf
	pdfinfo -f 1 -l 999 report.pdf

# Removes generated outputs only; original source files remain intact.
clean:
	rm -f report.pdf $(DIAGRAMS)
