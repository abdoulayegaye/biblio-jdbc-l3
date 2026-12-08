package sn.isi.biblio.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    private Integer id;
    private String label;

    public Category(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return "#" + id + " " + label;
    }
}
