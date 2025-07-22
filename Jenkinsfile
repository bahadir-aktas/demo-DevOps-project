pipeline
{
    agent any

    parameters
    {
        choice(name: 'SELECT_STAGE',
               choices: ['ALL', 'Sanity_Test', 'API_Test','Test','Test_Logs'],
               description: 'Select stage to run.')
    }

    environment
    {
        CONTAINER_NAME = 'flask_api-container'  // Name of the already running container
        API_URL = 'http://localhost:5000'// URL for your API
        apiResponse = ''
    }

    stages
    {
        stage('Sanity_Test')
        {
            when
            {
                anyOf
                {
                    expression { params.SELECT_STAGE == 'Sanity_Test' }
                    expression { params.SELECT_STAGE == 'ALL' }
                }
            }
            steps
            {
                script
                {
                    echo "123"
                }
            }
        }
        stage('API_Test')
        {
            when
            {
                anyOf
                {
                    expression { params.SELECT_STAGE == 'API_Test' }
                    expression { params.SELECT_STAGE == 'Test_Logs' }
                    expression { params.SELECT_STAGE == 'ALL' }
                }
            }
            steps
            {
                script
                {
                    try
                    {
                        // Check if the container is running
                        def containerStatus = sh(script: "docker ps --filter 'name=${CONTAINER_NAME}' --format '{{.Status}}'", returnStdout: true).trim()

                        if (containerStatus == "")
                        {
                            error("Docker container ${CONTAINER_NAME} is not running!")
                        } else
                        {
                            echo "Container ${CONTAINER_NAME} is running."
                        }

                        // Send a request to the API
                         def apiResponseRaw = sh(script: "curl -s ${API_URL}", returnStdout: true).trim()
                         echo "Raw API response: ${apiResponseRaw}"
                         def jsonResponse = new groovy.json.JsonSlurper().parseText(apiResponseRaw)
                         def message = jsonResponse.message?.toString()

                         if (message)
                         {
                            env.apiResponse = message
                            echo "API Response stored in env: ${env.apiResponse}"
                         } else
                         {
                            error("API response does not contain 'message'.")
                         }
                         } catch (Exception e)
                         {
                            error("Test failed: ${e.message}")
                         }
                }
            }
        }

        stage('Test')
        {
            when
            {
                anyOf
                {
                    expression { params.SELECT_STAGE == 'Test' }
                    expression { params.SELECT_STAGE == 'ALL' }
                }
            }
            steps
            {
                script
                {
                    echo "123"
                }
            }
        }

        stage('Test_Logs')
        {
            when
            {
                anyOf
                {
                    expression { params.SELECT_STAGE == 'Test_Logs'}
                    expression { params.SELECT_STAGE == 'Test'}
                    expression { params.SELECT_STAGE == 'ALL'}
                }
            }
            steps
            {
                script
                {
                   echo "Checking env.apiResponse: ${env.apiResponse}"
                    if (env.apiResponse)
                    {
                        echo "✅ API Response from previous stage: ${env.apiResponse}"
                    } else
                    {
                        error("🚫 API response was not available from the previous stage. Did API_Test run?")
                    }
                }
            }
        }
    }
}
