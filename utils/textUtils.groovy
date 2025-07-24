// utils/textUtils.groovy
import groovy.json.JsonSlurper

def extractMessage(String jsonStr) {
    def jsonObj = new JsonSlurper().parseText(jsonStr)
    return jsonObj.message as String
}

def saveMessageToFile(String message, String fileName) {
    writeFile file: fileName, text: message
}

def readMessageFromFile(String fileName) {
    return readFile(fileName).trim()
}

return this
