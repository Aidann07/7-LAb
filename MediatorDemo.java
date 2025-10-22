import java.util.*;
interface IMediator {
    void registerColleague(Colleague c);
    void sendMessage(String message, Colleague sender);
    void sendPrivateMessage(String message, Colleague sender, String recipientName);
    void unregisterColleague(Colleague c);
    void createGroup(String groupName, List<String> memberNames);
    void sendGroupMessage(String groupName, String message, Colleague sender);
}
abstract class Colleague {
    protected IMediator mediator;
    protected final String name;
    Colleague(IMediator mediator, String name){
        this.mediator = mediator;
        this.name = name;
    }
    abstract void receiveMessage(String message, String from);
    String getName(){ return name; }
}

// Конкретті посредник
class ChatMediator implements IMediator {
    private final Map<String, Colleague> colleagues = new HashMap<>();
    private final Map<String, Set<String>> groups = new HashMap<>();
    private final List<String> history = new ArrayList<>();

    public void registerColleague(Colleague c){
        if(c == null) return;
        colleagues.put(c.getName(), c);
        log("Тіркелді: " + c.getName());
    }

    public void unregisterColleague(Colleague c){
        if(c == null) return;
        colleagues.remove(c.getName());
        log("Тіркелуден алынды: " + c.getName());
    }

    public void sendMessage(String message, Colleague sender){
        if(!colleagues.containsKey(sender.getName())){
            System.out.println("Қате: жіберуші тіркелмеген.");
            return;
        }
        for(Colleague c : colleagues.values()){
            if(!c.getName().equals(sender.getName())){
                c.receiveMessage(message, sender.getName());
            }
        }
        log("Жалпы хабар "+ sender.getName() +"-тан: " + message);
    }

    public void sendPrivateMessage(String message, Colleague sender, String recipientName){
        Colleague recipient = colleagues.get(recipientName);
        if(recipient == null){
            System.out.println("Қате: қабылдаушы табылған жоқ: '" + recipientName + "'.");
            return;
        }
        recipient.receiveMessage(message, sender.getName() + " (жеке)");
        log("Жеке хабар " + sender.getName() + " -> " + recipientName + ": " + message);
    }

    public void createGroup(String groupName, List<String> memberNames){
        Set<String> set = new HashSet<>();
        for(String name : memberNames){
            if(colleagues.containsKey(name)) set.add(name);
        }
        groups.put(groupName, set);
        log("Топ құрылды: " + groupName + " мүшелері=" + set);
    }

    public void sendGroupMessage(String groupName, String message, Colleague sender){
        Set<String> members = groups.get(groupName);
        if(members == null){
            System.out.println("Қате: топ табылған жоқ: " + groupName);
            return;
        }
        for(String name : members){
            if(!name.equals(sender.getName())){
                Colleague c = colleagues.get(name);
                if(c != null) c.receiveMessage(message, sender.getName() + " (топ:" + groupName + ")");
            }
        }
        log("Топқа хабар " + groupName + " — " + sender.getName() + ": " + message);
    }

    private void log(String s){
        history.add(s);
        System.out.println("[Mediator LOG] " + s);
    }

    public void printHistory(){
        System.out.println("=== Посредниктің тарихы ===");
        history.forEach(System.out::println);
    }
}
class User extends Colleague {
    User(IMediator mediator, String name){ super(mediator, name); }
    void send(String message){ System.out.println(name + " жібереді: " + message); mediator.sendMessage(message, this); }
    void sendPrivate(String message, String to){ System.out.println(name + " -> (жеке) " + to + ": " + message); mediator.sendPrivateMessage(message, this, to); }
    void sendGroup(String groupName, String message){ System.out.println(name + " -> (топ:" + groupName + ") " + message); mediator.sendGroupMessage(groupName, message, this); }
    public void receiveMessage(String message, String from){ System.out.println(name + " алды хабарды " + from + ": " + message); }
}
public class MediatorDemo {
    public static void main(String[] args){
        ChatMediator mediator = new ChatMediator();

        User alice = new User(mediator, "Алиса");
        User bob = new User(mediator, "Боб");
        User charlie = new User(mediator, "Чарли");
        User dave = new User(mediator, "Дауд");

        mediator.registerColleague(alice);
        mediator.registerColleague(bob);
        mediator.registerColleague(charlie);
        mediator.registerColleague(dave);

        // Жалпы чат
        alice.send("Барлығына сәлем!");
        bob.send("Сәлем, Алиса!");

        // Жеке хабар
        charlie.sendPrivate("Кешкісін кездесесің бе?", "Алиса");
        charlie.sendPrivate("Мынаға жеке — жоқ адамға", "ЖоқАдам"); // қате тексеру

        // Топ
        mediator.createGroup("team", Arrays.asList("Алиса", "Боб", "Дауд"));
        dave.sendGroup("team", "Кездесу 18:00-де");

        // Біреу шығару
        mediator.unregisterColleague(bob);
        alice.send("Боб енді жоқ — тексеру");

        // Журнал
        mediator.printHistory();
    }
}
