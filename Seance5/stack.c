#include <stdlib.h>
#include "stack.h"

Scope* scope_push(Scope* parent) {
    Scope* s = malloc(sizeof(Scope));
    if (s == NULL) return NULL;
    s->vars = map_create(8);
    s->parent = parent;
    return s;
}

Scope* scope_pop(Scope* top) {
    if (top == NULL) return NULL;
    Scope* parent = top->parent;
    map_free(top->vars);
    free(top);
    return parent;
}

void scope_declare(Scope* top, const char* name, int value) {
    map_put(top->vars, name, value);
}

int* scope_get(Scope* top, const char* name) {
    for (Scope* s = top; s != NULL; s = s->parent) {
        int* value = map_get(s->vars, name);
        if (value != NULL) return value;
    }
    return NULL;
}