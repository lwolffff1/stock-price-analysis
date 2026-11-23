package stock_price_analyze;

import org.springframework.boot.SpringApplication;
import org.springframework.cache.annotation.EnableCaching;

import org.springframework.boot.autoconfigure.SpringBootApplication;
/**
 * Hello world!
 *
 */
@SpringBootApplication 
@EnableCaching
public class App 
{

    public static void main(String[] args) {

        System.out.println("BEFORE SPRING BOOT");

        SpringApplication.run(App.class, args);

        System.out.println("AFTER SPRING BOOT");
    }
}
