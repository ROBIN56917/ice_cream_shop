package co.edu.umanizales.ice_cream_shop.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee extends Person {
    private String role;

    public Employee(String id, String firstName, String lastName, String email, String role) {
        super(id, firstName, lastName, email);
        this.role = role;
    }
}
