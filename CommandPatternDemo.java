import java.util.*;

// Интерфейс команды
interface Command {
    void execute();
    void undo();
    String name();
}

// Null-object для не назначенных кнопок
class NoCommand implements Command {
    public void execute() { System.out.println("[NoCommand] Бұл батырмада команда тағайындалмаған."); }
    public void undo() { System.out.println("[NoCommand] Қайтарылатын әрекет жоқ."); }
    public String name() { return "NoCommand"; }
}

// Жеңіл логирование (консоль және жады)
class CommandLogger {
    private final List<String> history = new ArrayList<>();
    void log(String entry) {
        history.add(entry);
        System.out.println("[LOG] " + entry);
    }
    List<String> getHistory() { return Collections.unmodifiableList(history); }
}

// Құрылғылар
class Light {
    private final String location;
    Light(String location){ this.location = location; }
    void on(){ System.out.println(location + ": Жарық жанды."); }
    void off(){ System.out.println(location + ": Жарық сөніп қалды."); }
}

class Television {
    private final String location;
    Television(String location){ this.location = location; }
    void on(){ System.out.println(location + ": Теледидар қосылды."); }
    void off(){ System.out.println(location + ": Теледидар өшті."); }
}

class AirConditioner {
    private final String location;
    private int temperature = 24;
    AirConditioner(String location){ this.location = location; }
    void on(){ System.out.println(location + ": Кондиционер қосылды. Температура " + temperature + "°C"); }
    void off(){ System.out.println(location + ": Кондиционер өшті."); }
    void setTemperature(int t){ temperature = t; System.out.println(location + ": Температура " + temperature + "°C деп орнатылды"); }
}

// Нақты командалар
class LightOnCommand implements Command {
    private final Light light;
    LightOnCommand(Light l){ this.light = l; }
    public void execute(){ light.on(); }
    public void undo(){ light.off(); }
    public String name(){ return "LightOn"; }
}

class LightOffCommand implements Command {
    private final Light light;
    LightOffCommand(Light l){ this.light = l; }
    public void execute(){ light.off(); }
    public void undo(){ light.on(); }
    public String name(){ return "LightOff"; }
}

class TvOnCommand implements Command {
    private final Television tv;
    TvOnCommand(Television tv){ this.tv = tv; }
    public void execute(){ tv.on(); }
    public void undo(){ tv.off(); }
    public String name(){ return "TvOn"; }
}

class TvOffCommand implements Command {
    private final Television tv;
    TvOffCommand(Television tv){ this.tv = tv; }
    public void execute(){ tv.off(); }
    public void undo(){ tv.on(); }
    public String name(){ return "TvOff"; }
}

class AcOnCommand implements Command {
    private final AirConditioner ac;
    AcOnCommand(AirConditioner ac){ this.ac = ac; }
    public void execute(){ ac.on(); }
    public void undo(){ ac.off(); }
    public String name(){ return "AcOn"; }
}

class SetAcTempCommand implements Command {
    private final AirConditioner ac;
    private final int newTemp;
    SetAcTempCommand(AirConditioner ac, int temp){ this.ac = ac; this.newTemp = temp; }
    public void execute(){ ac.setTemperature(newTemp); }
    public void undo(){ ac.setTemperature(24); }
    public String name(){ return "SetAcTemp(" + newTemp + ")"; }
}

// Макрокоманда — бірқатар команданы қатар орындайды
class MacroCommand implements Command {
    private final List<Command> commands;
    private final String macroName;
    MacroCommand(String macroName, List<Command> commands){
        this.commands = new ArrayList<>(commands);
        this.macroName = macroName;
    }
    public void execute(){
        System.out.println("Макрокоманда орындалуда: " + macroName);
        for(Command c : commands) c.execute();
    }
    public void undo(){
        System.out.println("Макрокоманданы кері қайтару: " + macroName);
        ListIterator<Command> it = commands.listIterator(commands.size());
        while(it.hasPrevious()) it.previous().undo();
    }
    public String name(){ return "Macro:" + macroName; }
}

// Пульт — бірнеше слот, undo стекі, лог
class RemoteControl {
    private final Command[] onCommands;
    private final Command[] offCommands;
    private final Stack<Command> undoStack = new Stack<>();
    private final CommandLogger logger;

    RemoteControl(int slots, CommandLogger logger){
        this.logger = logger;
        onCommands = new Command[slots];
        offCommands = new Command[slots];
        Command no = new NoCommand();
        for(int i=0;i<slots;i++){
            onCommands[i] = no;
            offCommands[i] = no;
        }
    }

    void setCommand(int slot, Command on, Command off){
        if(slot < 0 || slot >= onCommands.length) {
            System.out.println("Қате: слот дұрыс емес: " + slot);
            return;
        }
        onCommands[slot] = on != null ? on : new NoCommand();
        offCommands[slot] = off != null ? off : new NoCommand();
        logger.log("Слот " + slot + " орнатылды -> ON:" + onCommands[slot].name() + " OFF:" + offCommands[slot].name());
    }

    void pressOn(int slot){
        if(validSlot(slot)){
            try {
                onCommands[slot].execute();
                undoStack.push(onCommands[slot]);
                logger.log("ON орындалды слот " + slot + " (" + onCommands[slot].name() + ")");
            } catch(Exception ex){
                System.out.println("Команданы орындауда қате: " + ex.getMessage());
            }
        }
    }

    void pressOff(int slot){
        if(validSlot(slot)){
            try {
                offCommands[slot].execute();
                undoStack.push(offCommands[slot]);
                logger.log("OFF орындалды слот " + slot + " (" + offCommands[slot].name() + ")");
            } catch(Exception ex){
                System.out.println("Команданы орындауда қате: " + ex.getMessage());
            }
        }
    }

    void pressUndo(){
        if(undoStack.isEmpty()){
            System.out.println("Қайтарылатын әрекет жоқ.");
            return;
        }
        Command c = undoStack.pop();
        c.undo();
        logger.log("Undo командасы: " + c.name());
    }

    private boolean validSlot(int slot){
        if(slot < 0 || slot >= onCommands.length){
            System.out.println("Слот ауқымынан шықты: " + slot);
            return false;
        }
        return true;
    }
}

// Демонстрация
public class CommandPatternDemo {
    public static void main(String[] args){
        CommandLogger logger = new CommandLogger();

        // Құрылғылар
        Light living = new Light("Қонақ бөлме");
        Television tv = new Television("Қонақ бөлме");
        AirConditioner ac = new AirConditioner("Жатын бөлме");

        // Командалар
        Command lightOn = new LightOnCommand(living);
        Command lightOff = new LightOffCommand(living);
        Command tvOn = new TvOnCommand(tv);
        Command tvOff = new TvOffCommand(tv);
        Command acOn = new AcOnCommand(ac);
        Command setAc22 = new SetAcTempCommand(ac, 22);

        // Макро («Жылы кеш» режимі)
        MacroCommand cosyEvening = new MacroCommand("Жылы кеш",
                Arrays.asList(lightOn, tvOn, setAc22));

        // Пульт 3 слот
        RemoteControl remote = new RemoteControl(3, logger);
        remote.setCommand(0, lightOn, lightOff);
        remote.setCommand(1, tvOn, tvOff);
        remote.setCommand(2, cosyEvening, acOn);

        System.out.println("=== Жарықты басқару ===");
        remote.pressOn(0);
        remote.pressOff(0);
        remote.pressUndo();

        System.out.println("\n=== Теледидарды басқару ===");
        remote.pressOn(1);
        remote.pressOff(1);

        System.out.println("\n=== Макрокоманда ===");
        remote.pressOn(2); // cosyEvening орындайды
        remote.pressUndo(); // макроны болдырмайтынын тексереді

        System.out.println("\n=== Журнал тарихы ===");
        logger.getHistory().forEach(System.out::println);
    }
}
