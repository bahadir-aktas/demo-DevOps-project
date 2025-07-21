pipeline
{
    agent any

    environment
    {
        CONTAINER_NAME = 'flask_api-container'  // Name of the already running container
        API_URL = 'http://localhost:5000'    // URL for your API
    }

    stages
    {
        stage('Test API')
        {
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
                        def apiResponse = sh(script: "curl -s -o /dev/null -w '%{http_code}' ${API_URL}", returnStdout: true).trim()

                        // Check if the HTTP response code is 200 (OK)
                        if (apiResponse == "200")
                        {
                            echo "API is reachable. HTTP Status: ${apiResponse}"
                        } else
                        {
                            error("API is not reachable. HTTP Status: ${apiResponse}")
                        }

                    } catch (Exception e)
                    {
                        error("Test failed: ${e.message}")
                    }
                }
            }
        }

        stage('if it fails?')
        {
            steps
            {
                echo 'The "Test API" stage has failed. Handling failure here.'
                echo 'Please check the container status and API availability.'
            }
        }
    }
}
