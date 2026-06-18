package com.example.lt.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.IOException;

public class AuthorityDeserializer extends StdDeserializer<GrantedAuthority> {
    public AuthorityDeserializer() {
        super(GrantedAuthority.class);
    }
    @Override
    public GrantedAuthority deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.readValueAsTree();
        String authority = node.get("authority").asText();
        return new SimpleGrantedAuthority(authority);
    }
}
