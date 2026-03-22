import java.util.*;

class InvalidBookingException extends Exception{
    InvalidBookingException(String msg){super(msg);}
}

class BookingRequest{
    String guest,room;
    BookingRequest(String g,String r){guest=g;room=r;}
}

class ReservationRecord{
    String id,guest,room;
    ReservationRecord(String i,String g,String r){id=i;guest=g;room=r;}
    public String toString(){return id+" | "+guest+" | "+room;}
}

class BookingHistory{
    List<ReservationRecord> list=new ArrayList<>();
    void add(ReservationRecord r){list.add(r);}
    List<ReservationRecord> get(){return list;}
}

class BookingService{
    Map<String,Integer> inventory=new HashMap<>();
    Map<String,String> reservations=new HashMap<>();
    Queue<BookingRequest> queue=new LinkedList<>();
    BookingHistory history;
    int counter=1;

    BookingService(BookingHistory h){
        history=h;
        inventory.put("Single Room",5);
        inventory.put("Double Room",3);
        inventory.put("Suite Room",2);
    }

    void addRequest(String g,String r){queue.offer(new BookingRequest(g,r));}

    void validate(BookingRequest r) throws InvalidBookingException{
        if(!inventory.containsKey(r.room))
            throw new InvalidBookingException("Invalid room type: "+r.room);
        if(inventory.get(r.room)<=0)
            throw new InvalidBookingException("No rooms available for "+r.room);
    }

    void process(){
        while(!queue.isEmpty()){
            BookingRequest r=queue.poll();
            try{
                validate(r);

                String id=r.room.replace(" ","")+"-"+counter++;
                inventory.put(r.room,inventory.get(r.room)-1);
                reservations.put(r.guest,id);
                history.add(new ReservationRecord(id,r.guest,r.room));

                System.out.println("Confirmed "+r.guest+" -> "+id);

            }catch(InvalidBookingException e){
                System.out.println("Booking Failed for "+r.guest+" : "+e.getMessage());
            }
        }
    }

    String getReservation(String guest){return reservations.get(guest);}

    void showInventory(){
        System.out.println("\nInventory:");
        for(String k:inventory.keySet())
            System.out.println(k+" : "+inventory.get(k));
    }
}

class AddOnService{
    String name; double cost;
    AddOnService(String n,double c){name=n;cost=c;}
}

class AddOnServiceManager{
    Map<String,List<AddOnService>> map=new HashMap<>();

    void add(String id,AddOnService s){
        map.computeIfAbsent(id,k->new ArrayList<>()).add(s);
    }

    double total(String id){
        double t=0;
        for(AddOnService s:map.getOrDefault(id,new ArrayList<>()))
            t+=s.cost;
        return t;
    }

    void show(String id){
        for(AddOnService s:map.getOrDefault(id,new ArrayList<>()))
            System.out.println(s.name+" "+s.cost);
    }
}

class BookingReport{
    BookingHistory history;
    BookingReport(BookingHistory h){history=h;}

    void showHistory(){
        System.out.println("\nHistory:");
        for(ReservationRecord r:history.get())
            System.out.println(r);
    }

    void report(){
        Map<String,Integer> m=new HashMap<>();
        for(ReservationRecord r:history.get())
            m.put(r.room,m.getOrDefault(r.room,0)+1);

        System.out.println("\nReport:");
        for(String k:m.keySet())
            System.out.println(k+" : "+m.get(k));
    }
}

public class Reservation{
    public static void main(String[] args){

        BookingHistory history=new BookingHistory();
        BookingService service=new BookingService(history);

        service.addRequest("Ash","Single Room");
        service.addRequest("Sam","Suite Room");
        service.addRequest("Yagyawalk","Double Room");
        service.addRequest("Hola","VIP Room");

        service.process();

        AddOnServiceManager addon=new AddOnServiceManager();
        String id=service.getReservation("Ash");

        addon.add(id,new AddOnService("Breakfast",15));
        addon.add(id,new AddOnService("Pickup",40));

        System.out.println("\nServices for "+id);
        addon.show(id);
        System.out.println("Total Cost: "+addon.total(id));

        BookingReport report=new BookingReport(history);
        report.showHistory();
        report.report();

        service.showInventory();
    }
}