# Simplified Yahtzee 

This is just a quick overview. For game description and rules refer to the Simplified_Yahtzee_description found in Moodle (tab: "1. Software Quality"). 

## Pre-requisites:
- JDK 17+ 
  - Check using ```java --version```
- Maven 3+
  - Check using ```mvn -version```
- Visual Studio Code is recommended. Other IDEs work as well, but you need to find out how to run tests on them.

## How to play:
- The game is played via a command-line interace (CLI) on a single PC by running the Java application
- Inputs are given using a combination of number keys and enter. Simply follow the printed instructions at each stage.

### Rules:
- 1-4 Players
- 13 rounds (one for each scoring category)
- 5 six sided dice
- Players take turns rolling dice and the game ends when all players have used their scoring categories
- Each category can be used once even if score would be 0
- Player can choose to reroll selected dice up to 2 times per round  
  
## Testing tips
- Create your tests inside the ```test``` folder. It is recommended to follow the same folder structure with your tests as the program itself.
- Name your test classes with following patterns:
  - ```**/Test*.java``` - *includes all of its subdirectories and all Java filenames that start with “Test”*.
  - ```**/*Test.java``` - *includes all of its subdirectories and all Java filenames that end with “Test”*.
  - ```**/*Tests.java``` - *includes all of its subdirectories and all Java filenames that end with “Tests”*.
  -  ```**/*TestCase.java``` - *includes all of its subdirectories and all Java filenames that end with “TestCase”*.
  - [Maven Surefire Plugin](https://maven.apache.org/surefire/maven-surefire-plugin/examples/inclusion-exclusion.html) scans for these by default so follow to avoid issues with finding the tests.

- Install [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) if using Visual Studio Code.
  - Or alternatively run tests via Maven in your CLI:
    - ```mvn test``` - run all tests
    - ```mvn -Dtest=TestClass test``` - run tests inside TestClass
    - ```mvn -Dtest=TestClass#mytest test```run mytest from TestClass
    - See surefire [documentation](https://maven.apache.org/surefire/maven-surefire-plugin/examples/single-test.html) for more filters

- See code examples provided in Moodle.

### Useful links:
- [Testing Java with Visual Studio Code](https://code.visualstudio.com/docs/java/java-testing)
- [JUnit Overview](https://docs.junit.org/6.1.3/overview.html)
- [Writing Tests using JUnit](https://docs.junit.org/6.1.3/writing-tests/intro.html)


## Troubleshooting / technical support
- Jesse.Jaaskelainen@oulu.fi (Slack: @jesse.​jaaskelainen)
- Juuso.Anttila@oulu.fi (Slack: @juuso.​anttila)
  - You can message us in Slack, via email, or in Moodle.
  - Or come to the exercises.