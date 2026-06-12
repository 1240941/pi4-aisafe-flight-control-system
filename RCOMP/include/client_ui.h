#ifndef RCOMP_CLIENT_UI_H
#define RCOMP_CLIENT_UI_H

#include <stddef.h>

void ui_trim_newline(char *s);
void ui_read_line(const char *prompt, char *buf, size_t cap);
void ui_print_auth_required(void);

#endif
