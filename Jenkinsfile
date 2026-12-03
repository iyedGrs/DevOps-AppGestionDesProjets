pipeline {
    agent any
    parameters {
        string(
            name: 'BACKEND_IMAGE_TAG',
            defaultValue: 'latest',
            description: 'Backend image tag to deploy (for example, latest or a backend build number)'
        )
        string(
            name: 'FRONTEND_IMAGE_TAG',
            defaultValue: 'latest',
            description: 'Frontend image tag to deploy (for example, latest or a frontend build number)'
        )
    }

    stages {
        stage('Deploy') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    sh '''
                        set +x
                        echo "$DOCKER_TOKEN" | docker login \
                            --username "$DOCKERHUB_USER" --password-stdin
                        trap 'docker logout >/dev/null 2>&1 || true' EXIT

                        export BACKEND_IMAGE_TAG="$BACKEND_IMAGE_TAG"
                        export FRONTEND_IMAGE_TAG="$FRONTEND_IMAGE_TAG"

                        docker compose pull
                        docker compose up -d --remove-orphans
                    '''
                }
            }
        }
    }
}  