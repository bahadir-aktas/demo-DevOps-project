import groovy.json.JsonSlurper

def getMessageFromJson(String jsonStr) {
    def jsonObj = new JsonSlurper().parseText(jsonStr)
    return jsonObj.message
}

return this
