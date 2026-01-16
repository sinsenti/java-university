JAVAC      := javac
JAVA       := java
SRC_DIR    := src
BIN_DIR    := bin

GUI_MAIN   := carmanagement.gui.MainFrame
CLI_MAIN   := carmanagement.core.Cars

# All sources
SOURCES    := $(shell find $(SRC_DIR) -name "*.java")

.PHONY: all classes gui cli run-gui run-cli clean

all: classes

# Compile everything in one javac call
classes: $(SOURCES)
	@mkdir -p $(BIN_DIR)
	$(JAVAC) -d $(BIN_DIR) $(SOURCES)

gui: run-gui
run-gui: classes
	$(JAVA) -cp $(BIN_DIR) $(GUI_MAIN)

cli: run-cli
run-cli: classes
	$(JAVA) -cp $(BIN_DIR) $(CLI_MAIN)
	$(JAVA) -cp bin carmanagement.core.CarCLI

clean:
	rm -rf $(BIN_DIR)

