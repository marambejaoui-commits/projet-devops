
pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'maramingenieuriaetdevops/task-management'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Compile') {
            steps {
                dir('backend/task-backend') {
                    sh 'mvn clean compile'
                }
            }
        }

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

        stage('Docker Build') {
            steps {
                dir('backend/task-backend') {
                    sh docker build \
                        --build-arg APP_VERSION=${BUILD_NUMBER} \
                        -t ${DOCKER_IMAGE}:${BUILD_NUMBER} \
                        -t ${DOCKER_IMAGE}:latest .
                }
            }
        }

        stage('Docker Image Verification') {
            steps {
                sh 'docker image inspect ${DOCKER_IMAGE}:${BUILD_NUMBER}'
            }
        }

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

        // Railway deployment will be activated
        // after configuring the Railway image source and token.
    }

    post {
        success {
            echo 'CI/CD pipeline: SUCCESS'
        }

        failure {
            echo 'Pipeline failed. Check the stage logs.'
        }
    }
}
