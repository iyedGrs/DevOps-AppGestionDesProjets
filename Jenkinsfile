pipeline {
    agent any
    environment {
        DOCKERHUB_USER = "hamoudi2"
        IMAGE_TAG = "${BUILD_NUMBER}"
    }
    stages {
        stage('Checkout'){
            steps {
                git branch: 'main',
                    url: 'https://github.com/iyedGrs/DevOps-AppGestionDesProjets.git'
            }
        }
        stage('Backend Build & Tests') {
            steps {
                dir('backend') {
                    sh 'mvn clean verify'
                }
            }
        }
        stage('Backend SonarQube Analysis'){
            steps {
                dir('backend') {
                    withSonarQubeEnv('sonarqube') {
                        sh '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                              -Dsonar.projectKey=DevOps-AppGestionDesProjets \
                              -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
                        '''
                    }
                }
            }
        }
        stage("Build Docker Images") {
            steps {
                sh '''
                    docker build -t ${DOCKERHUB_USER}/backend-app:${IMAGE_TAG} \
                                 -t ${DOCKERHUB_USER}/backend-app:latest \
                                 ./backend

                    docker build -t ${DOCKERHUB_USER}/frontend-app:${IMAGE_TAG} \
                                 -t ${DOCKERHUB_USER}/frontend-app:latest \
                                 ./frontend
                '''
            }
        }
        stage("Push Image to Docker Hub") {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    sh '''
                        echo "$DOCKER_TOKEN" | docker login \
                            -u "$DOCKER_USER" --password-stdin

                        docker push ${DOCKERHUB_USER}/backend-app:${IMAGE_TAG}
                        docker push ${DOCKERHUB_USER}/backend-app:latest

                        docker push ${DOCKERHUB_USER}/frontend-app:${IMAGE_TAG}
                        docker push ${DOCKERHUB_USER}/frontend-app:latest

                        docker logout
                    '''
                }
            }
        }
        stage("Deploy") {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    sh '''
                    export DOCKERHUB_USER=${DOCKERHUB_USER}
                    export IMAGE_TAG=${IMAGE_TAG}

                    docker compose pull
                    docker compose up -d --remove-orphans                
                '''
                }
            }
        }
    }
}  