package com.example.springbatch.writer;

import com.example.springbatch.model.Person;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

public class PersonWriter implements ItemWriter<Person> {

    @Override
    public void write(Chunk<? extends Person> chunk) throws Exception {

        System.out.println("Writing Chunk Data");

        for (Person person : chunk) {
            System.out.println(person);
        }
    }
}