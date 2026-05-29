package com.example.springbatch.listener;

import com.example.springbatch.model.Person;
import org.springframework.batch.core.SkipListener;

public class CustomSkipListener implements SkipListener<Person,Person> {
    @Override
    public void onSkipInRead(Throwable T){
        System.out.println("Error While reading records :"+ T.getMessage());
    }

    @Override
    public void onSkipInWrite(Person item, Throwable t) {
        System.out.println("Error while Writing Records:"+ item);
    }

    @Override
    public void onSkipInProcess(Person item, Throwable t) {
        System.out.println("Skipped item:"+item);
        System.out.println("reason:"+t.getMessage());
    }
}
