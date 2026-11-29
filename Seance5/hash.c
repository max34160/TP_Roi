#include <stdio.h>
#include <stdlib.h>
#include "hash.h"
#include "strings.h"

unsigned int hash_string(const char* key) {
    unsigned int hash = 0;
    for (; *key != '\0'; key++) {
        hash = hash * 33 + (unsigned char)*key;
    }
    return hash;
}

Entry* create_entry(const char* key, int value) {
    Entry* e = malloc(sizeof(Entry));
    if (e == NULL) return NULL;
    e->key = str_dup(key);
    e->value = value;
    e->next = NULL;
    return e;
}

HashMap* map_create(int capacity) {
    HashMap* map = malloc(sizeof(HashMap));
    if (map == NULL) return NULL;
    map->entries = calloc(capacity, sizeof(Entry*));  
    map->capacity = capacity;
    return map;
}

void map_put(HashMap* map, const char* key, int value) {
    unsigned int idx = hash_string(key) % map->capacity;

    for (Entry* e = map->entries[idx]; e != NULL; e = e->next) {
        if (str_equals(e->key, key)) {
            e->value = value;
            return;
        }
    }

    Entry* e = create_entry(key, value);
    if (e == NULL) return;
    e->next = map->entries[idx];
    map->entries[idx] = e;
}

int* map_get(const HashMap* map, const char* key) {
    unsigned int idx = hash_string(key) % map->capacity;
    for (Entry* e = map->entries[idx]; e != NULL; e = e->next) {
        if (str_equals(e->key, key)) {
            return &e->value;
        }
    }
    return NULL;
}

void map_print(const HashMap* map) {
    for (int i = 0; i < map->capacity; i++) {
        if (map->entries[i] == NULL) continue;
        printf("[%d]", i);
        for (Entry* e = map->entries[i]; e != NULL; e = e->next) {
            printf(" %s:%d", e->key, e->value);
        }
        printf("\n");
    }
}

void map_free(HashMap* map) {
    if (map == NULL) return;
    for (int i = 0; i < map->capacity; i++) {
        Entry* e = map->entries[i];
        while (e != NULL) {
            Entry* next = e->next;
            free(e->key);
            free(e);
            e = next;
        }
    }
    free(map->entries);
    free(map);
}