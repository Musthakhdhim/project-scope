package org.example.config;


import com.google.gson.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    @Override public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext ctx) {
        return new JsonPrimitive(src.format(FMT));
    }
    @Override public LocalDate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx)
            throws JsonParseException {
        return LocalDate.parse(json.getAsString(), FMT);
    }
}
