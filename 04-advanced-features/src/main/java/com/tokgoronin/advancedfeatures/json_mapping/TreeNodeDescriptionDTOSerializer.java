package com.tokgoronin.advancedfeatures.json_mapping;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class TreeNodeDescriptionDTOSerializer extends JsonSerializer<TreeNodeDescriptionDTO> {
    @Override
    public void serialize(TreeNodeDescriptionDTO descriptionDTO, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        // Do anything you want here, for example manually ignore null values
        gen.writeStartObject();

        if (descriptionDTO.getType() != null) {
            gen.writeStringField("type", descriptionDTO.getType());
        }
        if (descriptionDTO.getTags() != null) {
            gen.writeObjectField("tags", descriptionDTO.getTags());
        }
        if (descriptionDTO.getIcon() != null) {
            gen.writeStringField("icon", descriptionDTO.getIcon());
        }
        if (descriptionDTO.getColor() != null) {
            gen.writeStringField("color", descriptionDTO.getColor());
        }
        if (descriptionDTO.getStatus() != null) {
            gen.writeStringField("status", descriptionDTO.getStatus());
        }
        if (descriptionDTO.getBrand() != null) {
            gen.writeStringField("brand", descriptionDTO.getBrand());
        }
        if (descriptionDTO.getPrice() != null) {
            gen.writeNumberField("price", descriptionDTO.getPrice());
        }
        if (descriptionDTO.getOrigin() != null) {
            gen.writeStringField("origin", descriptionDTO.getOrigin());
        }
        if (descriptionDTO.getStyle() != null) {
            gen.writeStringField("style", descriptionDTO.getStyle());
        }
        if (descriptionDTO.getComfortLevel() != null) {
            gen.writeStringField("comfortLevel", descriptionDTO.getComfortLevel());
        }
        if (descriptionDTO.getOccasion() != null) {
            gen.writeStringField("occasion", descriptionDTO.getOccasion());
        }
        if (descriptionDTO.getTargetGender() != null) {
            gen.writeStringField("targetGender", descriptionDTO.getTargetGender());
        }

        gen.writeEndObject();
    }
}
