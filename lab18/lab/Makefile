JAVAC = javac
JAVA  = java
SRC   = NewsItem.java NewsRepository.java NewsServer.java ClientHandler.java NewsClient.java
CLASSES = $(SRC:.java=.class)

HOST ?= localhost
PORT ?= 5555

all: compile

compile: $(CLASSES)

%.class: %.java
	$(JAVAC) $<

run-server: compile
	$(JAVA) NewsServer $(PORT)

run-client: compile
	$(JAVA) NewsClient $(HOST) $(PORT)

clean:
	rm -f *.class
