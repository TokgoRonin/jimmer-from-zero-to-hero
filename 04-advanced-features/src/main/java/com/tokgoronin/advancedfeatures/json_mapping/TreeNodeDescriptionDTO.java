package com.tokgoronin.advancedfeatures.json_mapping;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.babyfish.jimmer.sql.Serialized;

import java.util.List;
import java.util.Objects;

/**
 * DTO for TreeNode description information.
 * Corresponds to the description field (jsonb type) of the tree_node table in the database.
 * Adding the {@code @Serialized} annotation to the class makes it a global JSON mapping.
 * Any entity that uses this class will automatically handle the mapping.
 * Since only classes can be defined, and not collections of classes, global JSON mapping cannot be used for collection types.
 */
@Serialized
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TreeNodeDescriptionDTO {

    /**
     * Node type: root/category/subcategory/group/product
     */
    private String type;

    /**
     * List of tags
     */
    private List<String> tags;

    /**
     * Icon identifier
     */
    private String icon;

    /**
     * Color code, e.g., #2E86AB
     */
    private String color;

    /**
     * Status: active/inactive, etc.
     */
    private String status;

    /**
     * Brand name
     */
    private String brand;

    /**
     * Price
     */
    private Double price;

    /**
     * Origin/Source
     */
    private String origin;

    /**
     * Style
     */
    private String style;

    /**
     * Comfort level
     */
    private String comfortLevel;

    /**
     * Occasion
     */
    private String occasion;

    /**
     * Target gender
     */
    private String targetGender;

    public TreeNodeDescriptionDTO() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getComfortLevel() {
        return comfortLevel;
    }

    public void setComfortLevel(String comfortLevel) {
        this.comfortLevel = comfortLevel;
    }

    public String getOccasion() {
        return occasion;
    }

    public void setOccasion(String occasion) {
        this.occasion = occasion;
    }

    public String getTargetGender() {
        return targetGender;
    }

    public void setTargetGender(String targetGender) {
        this.targetGender = targetGender;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TreeNodeDescriptionDTO that)) return false;
        return Objects.equals(getType(), that.getType()) && Objects.equals(getTags(), that.getTags()) && Objects.equals(getIcon(), that.getIcon()) && Objects.equals(getColor(), that.getColor()) && Objects.equals(getStatus(), that.getStatus()) && Objects.equals(getBrand(), that.getBrand()) && Objects.equals(getPrice(), that.getPrice()) && Objects.equals(getOrigin(), that.getOrigin()) && Objects.equals(getStyle(), that.getStyle()) && Objects.equals(getComfortLevel(), that.getComfortLevel()) && Objects.equals(getOccasion(), that.getOccasion()) && Objects.equals(getTargetGender(), that.getTargetGender());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getType(), getTags(), getIcon(), getColor(), getStatus(), getBrand(), getPrice(), getOrigin(), getStyle(), getComfortLevel(), getOccasion(), getTargetGender());
    }

    @Override
    public String toString() {
        return "TreeNodeDescriptionDTO{" +
               "type='" + type + '\'' +
               ", tags=" + tags +
               ", icon='" + icon + '\'' +
               ", color='" + color + '\'' +
               ", status='" + status + '\'' +
               ", brand='" + brand + '\'' +
               ", price=" + price +
               ", origin='" + origin + '\'' +
               ", style='" + style + '\'' +
               ", comfortLevel='" + comfortLevel + '\'' +
               ", occasion='" + occasion + '\'' +
               ", targetGender='" + targetGender + '\'' +
               '}';
    }

}
