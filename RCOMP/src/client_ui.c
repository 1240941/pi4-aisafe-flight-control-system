#include "client_ui.h"

#include <stdio.h>
#include <string.h>

void ui_trim_newline(char *s) {
    size_t n = strlen(s);
    while (n > 0 && (s[n - 1] == '\n' || s[n - 1] == '\r')) {
        s[--n] = '\0';
    }
}

void ui_read_line(const char *prompt, char *buf, size_t cap) {
    printf("%s", prompt);
    fflush(stdout);
    if (fgets(buf, (int) cap, stdin) == NULL) {
        buf[0] = '\0';
        return;
    }
    ui_trim_newline(buf);
}

void ui_print_auth_required(void) {
    printf("Authentication required.\n");
}
