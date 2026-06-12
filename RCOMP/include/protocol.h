#ifndef RCOMP_PROTOCOL_H
#define RCOMP_PROTOCOL_H

#include <stddef.h>

#define PROTOCOL_SUCCESS_PREFIX "SUCCESS:"
#define PROTOCOL_AUTH_FAILED "AUTH_FAILED"

int protocol_is_success(const char *response);
int protocol_is_auth_failed(const char *response);

#endif
