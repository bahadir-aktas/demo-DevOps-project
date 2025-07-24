// Method to write JSON to a file
def writeJsonToFile(data, fileName) {
    // Convert the data to JSON format and write it to the file
    writeFile file: fileName, text: groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(data))
    echo "JSON data written to ${fileName}"
}

// Method to read and print from the file
def readAndPrintFromFile(fileName) {
    // Read the file content and print it
    def fileContent = readFile(fileName).trim()
    if (fileContent) {
        echo "Content from file ${fileName}: ${fileContent}"
    } else {
        error("The file is empty or doesn't exist.")
    }
}

pipeline {
    agent any

    parameters {
        choice(name: 'SELECT_STAGE',
               choices: ['ALL', 'Sanity_Test', 'API_Test', 'Test', 'Test_Logs'],
               description: 'Select stage to run.')
    }

    environment {
        CONTAINER_NAME = 'flask_api-container'  // Name of the already running container
        API_URL = 'http://localhost:5000'  // URL for your API
        RESPONSE_FILE = 'api_response.json'  // File to store the API response
    }

    stages {
        stage('Sanity_Test') {
            when {
                anyOf {
                    expression { params.SELECT_STAGE == 'Sanity_Test' }
                    expression { params.SELECT_STAGE == 'ALL' }
                }
            }
            steps {
                script {
                    echo "Sanity Test stage"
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
                    try {
                        // Check if the container is running
                        def containerStatus = sh(script: "docker ps --filter 'name=${CONTAINER_NAME}' --format '{{.Status}}'", returnStdout: true).trim()

                        if (containerStatus == "") {
                            error("Docker container ${CONTAINER_NAME} is not running!")
                        } else {
                            echo "Container ${CONTAINER_NAME} is running."
                        }

                        // Send a request to the API
                        def apiResponseRaw = sh(script: "curl -s ${API_URL}", returnStdout: true).trim()

                        // Parse the JSON response using JsonSlurper (alternative to readJSON)
                        import groovy.json.JsonSlurper
                        def jsonSlurper = new JsonSlurper()
                        def jsonResponse = jsonSlurper.parseText(apiResponseRaw)

                        // Call the method to write JSON to the file
                        writeJsonToFile(jsonResponse, RESPONSE_FILE)

                    } catch (Exception e) {
                        error("Test failed: ${e.message}")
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
                    echo "Test stage"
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
                    try {
                        // Call the method to read and print from the file
                        readAndPrintFromFile(RESPONSE_FILE)
                    } catch (Exception e) {
                        error("Failed to print response from file: ${e.message}")
                    }
                }
            }
        }
    }
}
