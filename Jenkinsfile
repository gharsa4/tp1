pipeline {
    agent any

    options {
        timestamps()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Backend Tests') {
            steps {
                sh '''
                    CONTAINER="tp1-maven-${BUILD_NUMBER}"

                    docker run -d --name "$CONTAINER" \
                      maven:3.9.12-eclipse-temurin-21 tail -f /dev/null

                    trap 'docker rm -f "$CONTAINER" >/dev/null 2>&1 || true' EXIT

                    docker cp "$WORKSPACE/backend/." "$CONTAINER:/app/"

                    set +e
                    docker exec -w /app "$CONTAINER" mvn -B clean test
                    STATUS=$?
                    set -e

                    mkdir -p "$WORKSPACE/backend/target"
                    docker cp "$CONTAINER:/app/target/surefire-reports" \
                      "$WORKSPACE/backend/target/" || true

                    exit "$STATUS"
                '''
            }
        }

        stage('Frontend Build') {
            steps {
                sh '''
                    CONTAINER="tp1-node-${BUILD_NUMBER}"

                    docker run -d --name "$CONTAINER" \
                      node:22-alpine tail -f /dev/null

                    trap 'docker rm -f "$CONTAINER" >/dev/null 2>&1 || true' EXIT

                    docker cp "$WORKSPACE/frontend/." "$CONTAINER:/app/"

                    docker exec -w /app "$CONTAINER" sh -c \
                      "npm ci && npm run build"
                '''
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t tp1-crud-backend:jenkins ./backend'
                sh 'docker build -t tp1-crud-frontend:jenkins ./frontend'
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true,
                  testResults: 'backend/target/surefire-reports/TEST-*.xml'
        }
        success {
            echo 'Jenkins Pipeline completed successfully!'
        }
        failure {
            echo 'Jenkins Pipeline failed. Check the logs.'
        }
    }
}
