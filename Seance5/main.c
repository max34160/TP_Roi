#include <stdio.h>
#include "hash.h"
#include "stack.h"

static void read_var(Scope* top, const char* name) {
    int* v = scope_get(top, name);
    if (v == NULL) printf("NameError: %s\n", name);
    else printf("%s = %d\n", name, *v);
}

Scope* buy(Scope* top, int price) {
    top = scope_push(top);
    scope_declare(top, "price", price);
    scope_declare(top, "tax", 2);

    printf("  [dans buy] ");
    read_var(top, "price");  

    int* total = scope_get(top, "total");   
    *total = *total + *scope_get(top, "price") + *scope_get(top, "tax");

    return scope_pop(top);
}

int main(void) {
    
    // printf("hash(price)=%u hash(total)=%u\n", hash_string("price"), hash_string("total"));
    // HashMap* vars = map_create(8);
    // map_put(vars, "price", 12);
    // map_put(vars, "total", 0);
    // map_put(vars, "tax", 2);
    // map_print(vars);
    // printf("price = %d\n", *map_get(vars, "price"));
    // printf("discount = %s\n", map_get(vars, "discount") == NULL ? "NULL" : "?");
    // map_put(vars, "price", 15);
    // printf("price (après put 15) = %d\n", *map_get(vars, "price"));
    // map_free(vars);
    // Scope* top = scope_push(NULL);      
    // scope_declare(top, "price", 12);
    // scope_declare(top, "total", 0);
    // top = buy(top, 5);
    // read_var(top, "total");   
    // read_var(top, "price");   
    // read_var(top, "tax");     
    // top = buy(top, 10);
    // read_var(top, "total");  
    // top = scope_pop(top);     
    Scope* g = scope_push(NULL);
    scope_declare(g, "x", 3);
    scope_declare(g, "y", 4);
    scope_declare(g, "i", 0);
    read_var(g, "x");            
    read_var(g, "y");            
    read_var(g, "i");            
    map_print(g->vars);          
    scope_declare(g, "y", 40);   
    read_var(g, "y");            
    map_print(g->vars);         
    scope_pop(g);
    return 0;
}