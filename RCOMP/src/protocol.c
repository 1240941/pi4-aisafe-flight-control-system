#include "protocol.h"

#include <string.h>

int protocol_is_success(const char *response) {
    return response != NULL && strncmp(response, PROTOCOL_SUCCESS_PREFIX, strlen(PROTOCOL_SUCCESS_PREFIX)) == 0;
}

int protocol_is_auth_failed(const char *response) {
    return response != NULL && strcmp(response, PROTOCOL_AUTH_FAILED) == 0;
}
