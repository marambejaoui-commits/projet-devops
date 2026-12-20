
pipeline {
    agent any

    stages {

        // 1. Recuperer le code depuis GitHub
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        // 2. Compiler le backend
        stage('Compile') {
            steps {
                dir('backend/task-backend') {
                    sh 'mvn clean compile'
                }
            }
        }

        // 3. Executer les tests JUnit
        stage('Test') {
            steps {
                dir('backend/task-backend') {
                    withCredentials([
                        usernamePassword(
                            credentialsId: 'mysql-db-credentials',
                            usernameVariable: 'SPRING_DATASOURCE_USERNAME',
                            passwordVariable: 'SPRING_DATASOURCE_PASSWORD'
                        )
                    ]) {
                        sh 'mvn test'
                    }
                }
            }
        }

        // 4. Analyser le code avec SonarQube
        stage('SonarQube Analysis') {
            steps {
                dir('backend/task-backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar -Dsonar.projectKey=task-management'                    }
                }
            }
        }

        // 5. Generer le fichier JAR
        stage('Package') {
            steps {
                dir('backend/task-backend') {
                    sh 'mvn package -DskipTests'
                }
            }
        }
        stage('Verify Docker') {
    steps {
        sh 'docker --version'
        sh 'docker ps'
    }
}
    }
}
