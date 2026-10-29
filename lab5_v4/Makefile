JAVAC ?= javac
JAVA ?= java
JAVADOC ?= javadoc
MVN ?= mvn
ZIP ?= zip

SRC_DIR := src
APP_DIR := $(SRC_DIR)/lab5_v4
OUT_DIR := out
DOC_DIR := javadoc
ARCHIVE := lab5_v4_src.zip

APP_SOURCES := $(shell find $(APP_DIR) -name '*.java' -print)
ALL_SOURCES := $(shell find $(SRC_DIR) -name '*.java' -print)

.PHONY: all compile first test javadoc clean package

all: test

compile:
	@$(MVN) -q -DskipTests compile
	@echo "Исходные файлы скомпилированы."

first:
	@rm -rf $(OUT_DIR)
	@mkdir -p $(OUT_DIR)
	@$(JAVAC) -encoding UTF-8 -d $(OUT_DIR) $(APP_SOURCES)
	@$(JAVA) -cp $(OUT_DIR) lab5_v4.Main

test:
	@$(MVN) test

javadoc:
	@rm -rf $(DOC_DIR)
	@$(JAVADOC) -encoding UTF-8 -author -version -d $(DOC_DIR) -sourcepath $(SRC_DIR) lab5_v4
	@echo "JavaDoc создан в каталоге $(DOC_DIR)/. Откройте $(DOC_DIR)/index.html."

clean:
	@rm -rf $(OUT_DIR) $(DOC_DIR) target
	@echo "Результаты компиляции, JUnit и JavaDoc удалены."

package:
	@rm -f $(ARCHIVE)
	@$(ZIP) -r $(ARCHIVE) $(SRC_DIR) >/dev/null
	@echo "Создан архив: $(ARCHIVE)"
