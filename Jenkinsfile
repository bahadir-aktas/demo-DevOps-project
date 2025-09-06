pipeline {
    agent any

    parameters {
        choice(name: 'SELECT_STAGE',
               choices: ['ALL', 'Sanity_Test', 'API_Test', 'Test', 'Test_Logs'],
               description: 'Select stage to run.')
    }

    environment {
        CONTAINER_NAME = 'flask_api-container'
        API_URL = 'http://localhost:5000'
    }

    stages {

        stage('Load Utils') {
            steps {
                script {
                    utils = load 'utils/textUtils.groovy'
                }
            }
        }

        stage('Sanity_Test') {
            when {
                anyOf {
                    expression { params.SELECT_STAGE == 'Sanity_Test' }
                    expression { params.SELECT_STAGE == 'ALL' }
                }
            }
            steps {
                script {
                    echo "Sanity Tests are done."
                }
            }
        }

        stage('API_Test') {
            when {
                anyOf {
                    expression { params.SELECT_STAGE == 'API_Test' }
                    expression { params.SELECT_STAGE == 'Test_Logs' }
                    expression { params.SELECT_STAGE == 'ALL' }
                }
            }
            steps {
                script {
                    def messageFile = 'message.txt'
                    try {
                        def containerStatus = sh(
                            script: "docker ps --filter 'name=${CONTAINER_NAME}' --format '{{.Status}}'",
                            returnStdout: true
                        ).trim()
                        if (containerStatus == "") {
                            error("Docker container ${CONTAINER_NAME} is not running!")
                        } else {
                            echo "Container ${CONTAINER_NAME} is running."
                        }

                        def apiResponseRaw = sh(
                            script: "curl -s ${API_URL}",
                            returnStdout: true
                        ).trim()

                        def message = utils.extractMessage(apiResponseRaw)
                        utils.saveMessageToFile(message, messageFile)

                        echo "API message extracted and saved: ${message}"

                    } catch (Exception e) {
                        error("API_Test failed: ${e.message}")
                    }
                }
            }
        }

        stage('Test') {
            when {
                anyOf {
                    expression { params.SELECT_STAGE == 'Test' }
                    expression { params.SELECT_STAGE == 'ALL' }
                }
            }
            steps {
                script {
                    echo "Tests are in progress"
                }
            }
        }

        stage('Test_Logs') {
            when {
                anyOf {
                    expression { params.SELECT_STAGE == 'Test_Logs' }
                    expression { params.SELECT_STAGE == 'Test' }
                    expression { params.SELECT_STAGE == 'ALL' }
                }
            }
            steps {
                script {
                    def messageFile = 'message.txt'
                    def message = utils.readMessageFromFile(messageFile)
                    if (message) {
                        echo "Message read from file: ${message}"
                    } else {
                        echo "No message found in file."
                    }
                }
            }
        }
    }
}
