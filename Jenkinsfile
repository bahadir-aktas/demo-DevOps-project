pipeline {
    agent any

    environment {
        CONTAINER_NAME = 'flask_api-container'  // Name of the already running container
        API_URL = 'http://localhost:5000'    // URL for your API
    }

    stages {
        stage('Check if Container is Running') {
            steps {
                script {
                    // Check if the container is running
                    def containerStatus = sh(script: "docker ps --filter 'name=${CONTAINER_NAME}' --format '{{.Status}}'", returnStdout: true).trim()

                    if (containerStatus == "") {
                        error("Docker container ${CONTAINER_NAME} is not running!")
                    } else {
                        echo "Container ${CONTAINER_NAME} is running."
                    }
                }
            }
        }

        stage('Test API') {
            steps {
                script {
                    // Try to reach the API (retrying a few times in case of intermittent failures)
                    def retries = 3
                    def apiReachable = false

                    for (int i = 1; i <= retries; i++) {
                        try {
                            // Send a request to the API
                            def apiResponse = sh(script: "curl -s -o /dev/null -w '%{http_code}' ${API_URL}/your-endpoint", returnStdout: true).trim()

                            // Check if the HTTP response code is 200 (OK)
                            if (apiResponse == "200") {
                                apiReachable = true
                                echo "API is reachable. HTTP Status: ${apiResponse}"
                                break // Exit the loop if the API is reachable
                            } else {
                                echo "API is not reachable. HTTP Status: ${apiResponse}"
                            }
                        } catch (Exception e) {
                            echo "Attempt ${i} failed: ${e.message}"
                        }

                        // Sleep before retrying
                        if (!apiReachable && i < retries) {
                            echo "Retrying in 5 seconds..."
                            sleep 5
                        }
                    }

                    // If API is still not reachable after retries, fail the pipeline
                    if (!apiReachable) {
                        error("API could not be reached after ${retries} attempts.")
                    }
                }
            }
        }
    }

    post {
        always {
            cleanWs() // Clean workspace
        }

        success {
            echo 'Pipeline executed successfully'
        }

        failure {
            echo 'Pipeline failed'
        }
    }
}
