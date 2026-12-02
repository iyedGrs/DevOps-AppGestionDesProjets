pipeline {
    agent any
    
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
    }
}  