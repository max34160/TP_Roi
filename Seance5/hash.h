#ifndef HASH_H
#define HASH_H

typedef struct Entry {
    char* key;           
    int value;           
    struct Entry* next;  
} Entry;

typedef struct {
    Entry** entries;     
    int capacity;        
} HashMap;

unsigned int hash_string(const char* key);
Entry* create_entry(const char* key, int value);
HashMap* map_create(int capacity);
void map_put(HashMap* map, const char* key, int value);
int* map_get(const HashMap* map, const char* key);
void map_print(const HashMap* map);
void map_free(HashMap* map);

#endif