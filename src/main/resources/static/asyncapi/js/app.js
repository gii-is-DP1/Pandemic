
    const schema = {
  "asyncapi": "2.0.0",
  "info": {
    "title": "WebSocket API",
    "version": "1.0.0",
    "description": "Documentation for WebSocket endpoints",
    "contact": {
      "name": "Your Name",
      "email": "your.email@example.com"
    }
  },
  "servers": {
    "production": {
      "url": "wss://localhost:8080/ws",
      "protocol": "wss",
      "description": "Production server"
    },
    "development": {
      "url": "ws://localhost:8080/ws",
      "protocol": "ws",
      "description": "Development server"
    }
  },
  "channels": {
    "/topic/match/{gameId}": {
      "description": "Channel for a specific match in progress",
      "parameters": {
        "gameId": {
          "description": "ID of the match",
          "schema": {
            "type": "integer",
            "x-parser-schema-id": "gameId"
          }
        }
      },
      "subscribe": {
        "summary": "Subscribe to a specific match",
        "operationId": "subscribeToMatch",
        "message": {
          "contentType": "application/json",
          "payload": {
            "type": "object",
            "properties": {
              "gameId": {
                "type": "integer",
                "description": "ID of the match",
                "x-parser-schema-id": "<anonymous-schema-2>"
              }
            },
            "x-parser-schema-id": "<anonymous-schema-1>"
          },
          "x-parser-message-name": "<anonymous-message-1>"
        }
      }
    },
    "/topic/lobby/{gameId}": {
      "description": "Channel for a specific lobby",
      "parameters": {
        "gameId": {
          "description": "ID of the lobby",
          "schema": {
            "type": "integer",
            "x-parser-schema-id": "gameId"
          }
        }
      },
      "subscribe": {
        "summary": "Subscribe to a specific lobby",
        "operationId": "subscribeToLobby",
        "message": {
          "contentType": "application/json",
          "payload": {
            "type": "object",
            "properties": {
              "gameId": {
                "type": "integer",
                "description": "ID of the lobby",
                "x-parser-schema-id": "<anonymous-schema-4>"
              }
            },
            "x-parser-schema-id": "<anonymous-schema-3>"
          },
          "x-parser-message-name": "<anonymous-message-2>"
        }
      }
    },
    "/topic/lobby/{codeLobby}": {
      "description": "Channel for a specific private lobby",
      "parameters": {
        "codeLobby": {
          "description": "Code of the private lobby",
          "schema": {
            "type": "string",
            "x-parser-schema-id": "codeLobby"
          }
        }
      },
      "subscribe": {
        "summary": "Subscribe to a specific private lobby",
        "operationId": "subscribeToPrivateLobby",
        "message": {
          "contentType": "application/json",
          "payload": {
            "type": "object",
            "properties": {
              "codeLobby": {
                "type": "string",
                "description": "Code of the private lobby",
                "x-parser-schema-id": "<anonymous-schema-6>"
              }
            },
            "x-parser-schema-id": "<anonymous-schema-5>"
          },
          "x-parser-message-name": "<anonymous-message-3>"
        }
      }
    }
  },
  "components": {
    "schemas": {
      "Game": {
        "type": "object",
        "properties": {
          "id": {
            "type": "integer",
            "x-parser-schema-id": "<anonymous-schema-7>"
          }
        },
        "x-parser-schema-id": "Game"
      },
      "GameDTO": {
        "type": "object",
        "properties": {
          "id": {
            "type": "integer",
            "x-parser-schema-id": "<anonymous-schema-8>"
          }
        },
        "x-parser-schema-id": "GameDTO"
      },
      "LobbyDTO": {
        "type": "object",
        "properties": {
          "id": {
            "type": "integer",
            "x-parser-schema-id": "<anonymous-schema-9>"
          }
        },
        "x-parser-schema-id": "LobbyDTO"
      }
    }
  },
  "x-parser-spec-parsed": true,
  "x-parser-api-version": 3,
  "x-parser-spec-stringified": true
};
    const config = {"show":{"sidebar":true},"sidebar":{"showOperations":"byDefault"}};
    const appRoot = document.getElementById('root');
    AsyncApiStandalone.render(
        { schema, config, }, appRoot
    );
  