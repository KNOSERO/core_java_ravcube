# Operacje na kluczach

`CacheStore` udostępnia odczyt, zapis, usuwanie i operacje warunkowe.

~~~java
cache.put("order:42", "paid", Duration.ofMinutes(5));
Optional<String> status = cache.get("order:42", String.class);

boolean created = cache.putIfAbsent("lock:42", "owner", Duration.ofSeconds(30));
boolean replaced = cache.replace("order:42", "paid", "shipped", Duration.ofMinutes(5));
cache.delete("order:42");
~~~

`putIfAbsent` zwraca informację, czy utworzono wpis. `replace` zmienia wartość, gdy bieżąca odpowiada oczekiwanej. `get` zwraca pusty `Optional`, jeśli wpisu nie ma.
