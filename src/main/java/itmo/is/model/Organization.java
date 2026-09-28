package itmo.is.model;

public class Organization {
    private long id; //Значение поля должно быть больше 0, Значение этого поля должно быть уникальным, Значение этого поля должно генерироваться автоматически
    private String name; //Поле не может быть null, Строка не может быть пустой
    private Coordinates coordinates; //Поле не может быть null
    private java.util.Date creationDate; //Поле не может быть null, Значение этого поля должно генерироваться автоматически
    private Address officialAddress; //Поле может быть null
    private double annualTurnover; //Значение поля должно быть больше 0
    private long employeesCount; //Значение поля должно быть больше 0
    private Double rating; //Поле может быть null, Значение поля должно быть больше 0
    private String fullName; //Строка не может быть пустой, Длина строки не должна быть больше 1118, Поле не может быть null
    private OrganizationType type; //Поле может быть null
    private Address postalAddress; //Поле не может быть null
}
