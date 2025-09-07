# Pandemic Hot Zone-North America
Small project built with SpringBoot and React for the course project on DP1.
This is a fork of https://github.com/spring-projects/spring-petclinic  The main changes that have been performed were:
- Trimming several parts of the application to keep the example low
- Reorganize some parts of the code according to best practices introduced in the course
- Modifying the Controllers to work as RestControllers creating several API endpoings
- Modifying the security configuration to use JWT
- Creating a React frontend.

## To understand the structure of the project you can open the folder docs and there will be some diagrams and docs explaining the user stories, test plan and project architecture.


## Running  backend locally
Pandemic is a [Spring Boot](https://spring.io/guides/gs/spring-boot) application built using [Maven](https://spring.io/guides/gs/maven/). You can clone the project from the command line:


```
https://github.com/gii-is-DP1/DP1-2024-2025--l3-4.git

```

You can then access pandemic backend here: [http://localhost:8080/](http://localhost:8080/swagger-ui/index.html)



Or you can run it from Maven directly using the Spring Boot Maven plugin. If you do this it will pick up changes that you make in the project immediately (changes to Java source files require a compile as well - most people use an IDE for this):

```
./mvnw spring-boot:run
```
## Database configuration

In its default configuration, Pandemic uses an in-memory database (H2) which
gets populated at startup with data. The INSERTs are specified in the file data.sql.

## Working with React Pandemic in your IDE

### Prerequisites
The following items should be installed in your system:
* Java 17 or newer.
* Node.js 18 or newer.
* git command line tool (https://help.github.com/articles/set-up-git)
* Your preferred IDE 
  * Eclipse with the m2e plugin. Note: when m2e is available, there is an m2 icon in `Help -> About` dialog. If m2e is
  not there, just follow the install process here: https://www.eclipse.org/m2e/
  * [Spring Tools Suite](https://spring.io/tools) (STS)
  * IntelliJ IDEA
  * [VS Code](https://code.visualstudio.com)

### Steps:

1) On the command line
```
https://github.com/gii-is-DP1/DP1-2024-2025--l3-4.git
```
2) Inside Eclipse or STS
```
File -> Import -> Maven -> Existing Maven project
```

Then either build on the command line `./mvnw generate-resources` or using the Eclipse launcher (right click on project and `Run As -> Maven install`) to generate the css. Run the application main method by right clicking on it and choosing `Run As -> Java Application`.

3) Inside IntelliJ IDEA

In the main menu, choose `File -> Open` and select the Pandemic [pom.xml](pom.xml). Click on the `Open` button.


A run configuration named `GameAplication` should have been created for you if you're using a recent Ultimate
version. Otherwise, run the application by right clicking on the `GameAplication` main class and choosing
`Run 'GameAplication'`.

4) Navigate to Pandemic
Visit [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) in your browser.


## Looking for something in particular?

|Spring Boot Configuration | Class or Java property files                                                                                                                               |
|--------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------|
|The Main Class | [GameAplication](https://github.com/gii-is-DP1/spring-petclinic/blob/master/src/main/java/org/springframework/samples/petclinic/PetClinicApplication.java) |
|Properties Files | [application.properties](https://github.com/gii-is-DP1/spring-petclinic/blob/master/src/main/resources)                                                    |


## Starting the frontend

Pandemic is implemented with a React frontend in the folder named "frontend".
You can start the development server to see frontend using the command (maybe you should use the command npm install prior to this):
```
npm start
```
You can then access the Pandemic frontend at [http://localhost:3000](http://localhost:3000)

# Extra resources
## Allure
In addition to the test plan docs, the project counts with a tool named "Allure" that
generates a report with the last result of the tests execution and it organize them
in features, which are the different classes and in user stories.
To install Allure follow this steps:
### Steps:
1) Install scoop if you don't have it yet. To do this you can a powershell in your computer and write:
   Set-ExecutionPolicy RemoteSigned -scope CurrentUser
   iwr -useb get.scoop.sh | iex
2) Add scoop to the environment variables. To do this write in the powershell:$env:PATH += ";$env:USERPROFILE\scoop\shims"
3) Make sure it is correctly installed. To do this write in the powershell or a terminal: scoop --version.
4) Install allure. To do this write in the powershell: scoop install allure
5) Make sure it is correctly installed. To do this write in the powershell: allure --version
6) To generate a report make sure the directory allure-results exist, if not open your IDE terminal and write /.mvnwn clean test
7) To generate it now write in your IDE terminal allure-serve allure-results
8) If it did not work it may be because your IDE is not detecting the environment variable, to make sure in Intellij IDEA go to
   Build, Execution, Deployment > Build Tools > Maven > Runner. In the environment variables section edit the PATH variable to include your system variable and allure, something like:PATH=%PATH%;C:\Users\<your_user>\scoop\shims
# Mutation tests
There are special tests that the project includes, that consist in tests that "changes the code" with some mutation patterns called mutants,
these tests changes the code to test if your tests detected the changed and failed, which is called Mutation Killed, 
or if otherwise the tests were not strong enough and did not detect the mutation which is called Mutation Survived.
These tests generate pseudo-random mutations, these means that it is important to identify which mutation were important and which one not.
### html generation
To generate the html with the results of these tests write the following command in your IDE terminal:mvn org.pitest:pitest-maven:mutationCoverage
# Web Socket API
Due to the fact that the project uses web sockets to communicate with the frontend in real time in the match, the project has a web socket API because Swagger does not detect
another type of controller that is not Rest. It can be accessed in the following way: Open the html located in /src/main/java/resources/static/asyncapi/index.html
