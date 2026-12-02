package common.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface UserSession {
    int value() default 1;// создать одного

    boolean createAccount() default false;//создавать или нет счет

    int auth() default 1;// по умолчанию атворизовать первого созданного пользователя

    // @UserSession(value = 2, auth = 2)  - создать двух, войти под вторым
    int accounts() default 1;// количество счетов для каждого созданного пользователя
}
