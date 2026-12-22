
pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'maramingenieuriaetdevops/task-management'
    }

    stages {

        // 1. Récupérer le code depuis GitHub
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        // 2. Compiler le projet Spring Boot
        stage('Compile') {
            steps {
                dir('backend/task-backend') {
                    sh 'mvn clean compile'
                }
            }
        }

        // 3. Exécuter les tests unitaires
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

        // 4. Analyser la qualité du code avec SonarQube
        stage('SonarQube Analysis') {
            steps {
                dir('backend/task-backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar \
                            -Dsonar.projectKey=task-management
                        '''
                    }
                }
            }
        }

        // 5. Générer le fichier JAR
        stage('Package') {
            steps {
                dir('backend/task-backend') {
                    sh 'mvn package -DskipTests'
                }
            }
        }

        // 6. Vérifier Docker
        stage('Verify Docker') {
            steps {
                sh 'docker --version'
                sh 'docker ps'
            }
        }

        // 7. Construire les images Docker
        stage('Docker Build') {
            steps {
                dir('backend/task-backend') {
                    sh '''
                        docker build \
                            --build-arg APP_VERSION=${BUILD_NUMBER} \
                            -t ${DOCKER_IMAGE}:${BUILD_NUMBER} \
                            -t ${DOCKER_IMAGE}:latest .
                    '''
                }
            }
        }

        // 8. Vérifier que l'image Docker existe
        stage('Docker Image Verification') {
            steps {
                sh 'docker image inspect ${DOCKER_IMAGE}:${BUILD_NUMBER}'
            }
        }

        // 9. Envoyer les images vers Docker Hub
        stage('Docker Hub Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USERNAME',
                        passwordVariable: 'DOCKERHUB_PASSWORD'
                    )
                ]) {
                    sh '''
                        echo "$DOCKERHUB_PASSWORD" | docker login \
                            -u "$DOCKERHUB_USERNAME" --password-stdin

                        docker push ${DOCKER_IMAGE}:${BUILD_NUMBER}
                        docker push ${DOCKER_IMAGE}:latest

                        docker logout
                    '''
                }
            }
        }
    }

    // Résultat final du pipeline
    post {
        success {
            echo 'CI/CD pipeline: SUCCESS'
        }

        failure {
            echo 'Pipeline failed. Check the stage logs.'
        }
    }
}
