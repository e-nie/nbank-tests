package common.storage;

import api.models.CreateUserRequest;
import api.steps.UserSteps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class SessionStorage {
    /*
    ThreadLocal - способ сделать SessionStorage потокобезопасным

    Каждый поток, обращаясь к INSTANCE.get(), получает свою КОПИЮ

    На самом дела под потоком хранится вот это Map<Thread, SessionStorage>,
     обращаясь к нему по ключу Thread мы получаем его Session Storage

     Тест1 : создал юзеров, положил в SessionStorage (СВОЯ КОПИЯ), работает с ними
     Тест2 : создал юзеров, положил в SessionStorage (СВОЯ КОПИЯ), работает с ними
     Тест3 : создал юзеров, положил в SessionStorage (СВОЯ КОПИЯ), работает с ними
     */

    private static final ThreadLocal<SessionStorage> INSTANCE = ThreadLocal.withInitial(SessionStorage::new);

    private final LinkedHashMap<CreateUserRequest, UserSteps> userStepsMap = new LinkedHashMap<>();

    private SessionStorage() {
    }

    public static void addUsers(List<CreateUserRequest> users) {
        for (CreateUserRequest user : users) {
            INSTANCE.get().userStepsMap.put(user, new UserSteps(user.getUsername(), user.getPassword()));
        }
    }

    /**
     * возвращаем объект CreateUserRequest по его порядковому номеру в списке созданных пользователей
     *
     * @param number Порядковый номер, начиная с 1(а не с 0)
     * @return Объект CreateUserRequest, соответствующий указанному порядковому номеру.
     **/
    public static CreateUserRequest getUser(int number) {
        return new ArrayList<>(INSTANCE.get().userStepsMap.keySet()).get(number - 1);
    }

    public static CreateUserRequest getUser() {
        return getUser(1);
    }

    public static UserSteps getSteps(int number) {
        return new ArrayList<>(INSTANCE.get().userStepsMap.values()).get(number - 1);
    }

    public static UserSteps getSteps() {
        return getSteps(1);
    }

    public static void clear() {
        INSTANCE.get().userStepsMap.clear();
    }

}
