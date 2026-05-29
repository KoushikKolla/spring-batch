package com.example.springbatch.processor;

import com.example.springbatch.model.Person;
import org.springframework.batch.item.ItemProcessor;

public class PersonProcessor implements ItemProcessor<Person, Person> {

    @Override
    public Person process(Person person) throws Exception {


        if(person.getAge()<30){
            System.out.println("Skipping Person"+person.getFirstName());
            return null;
        }

        if (person.getFirstName().equalsIgnoreCase("Bob")) {

            System.out.println("Temporary Error for Bob");

            throw new RuntimeException("Temporary Exception");
        }
        String firstName = person.getFirstName().toUpperCase();
        String lastName = person.getLastName().toUpperCase();

        Person transformedPerson = new Person();

        transformedPerson.setFirstName(firstName);
        transformedPerson.setLastName(lastName);
        transformedPerson.setAge(person.getAge());

        return transformedPerson;
    }
}