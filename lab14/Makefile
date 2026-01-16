JAVAC = javac
JAVA  = java
SRC_DIR = src
BIN_DIR = bin
MAIN_CLASS = carmanagement.core.CarCLI

SOURCES := $(shell find $(SRC_DIR) -name "*.java")

.PHONY: all clean run

all: $(BIN_DIR)/.compiled

$(BIN_DIR)/.compiled: $(SOURCES)
	@mkdir -p $(BIN_DIR)
	$(JAVAC) -d $(BIN_DIR) $(SOURCES)
	@touch $(BIN_DIR)/.compiled

run: all
	$(JAVA) -cp $(BIN_DIR) $(MAIN_CLASS)

clean:
	rm -rf $(BIN_DIR)

# make clean
# make
# make run

