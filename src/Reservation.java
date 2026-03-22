import java.util.*;

class BookingException extends Exception{
    BookingException(String m){super(m);}
}

class BookingRequest{
    String guest,room;
    BookingRequest(String g,String r){guest=g;room=r;}
}

class ReservationRecord{
    String id,guest,room,status="ACTIVE";
    ReservationRecord(String i,String g,String r){id=i;guest=g;room=r;}
    public String toString(){return id+" | "+guest+" | "+room+" | "+status;}
}

class BookingQueue{
    Queue<BookingRequest> q=new LinkedList<>();
    synchronized void add(BookingRequest r){q.offer(r);}
    synchronized BookingRequest get(){return q.poll();}
}

class Inventory{
    Map<String,Integer> rooms=new HashMap<>();
    Inventory(){
        rooms.put("Single Room",5);
        rooms.put("Double Room",3);
        rooms.put("Suite Room",2);
    }
    synchronized boolean available(String r){
        return rooms.containsKey(r) && rooms.get(r)>0;
    }
    synchronized void decrease(String r){
        rooms.put(r,rooms.get(r)-1);
    }
    synchronized void increase(String r){
        rooms.put(r,rooms.get(r)+1);
    }
    void show(){
        System.out.println("\nInventory:");
        for(String k:rooms.keySet())
            System.out.println(k+" : "+rooms.get(k));
    }
}

class BookingHistory{
    List<ReservationRecord> list=new ArrayList<>();
    synchronized void add(ReservationRecord r){
        list.add(r);
    }
    synchronized ReservationRecord find(String id){
        for(ReservationRecord r:list)
            if(r.id.equals(id))
                return r;
        return null;
    }
    void show(){
        System.out.println("\nHistory:");
        for(ReservationRecord r:list)
            System.out.println(r);
    }
}

class BookingService{
    Inventory inv;
    BookingHistory history;
    Map<String,String> guestMap=new HashMap<>();
    int counter=1;

    BookingService(Inventory i,BookingHistory h){
        inv=i;
        history=h;
    }

    synchronized void allocate(BookingRequest r){
        try{
            if(!inv.rooms.containsKey(r.room))
                throw new BookingException("Invalid room type "+r.room);

            if(!inv.available(r.room))
                throw new BookingException("No rooms available for "+r.room);

            String id=r.room.replace(" ","")+"-"+counter++;
            inv.decrease(r.room);

            guestMap.put(r.guest,id);
            history.add(new ReservationRecord(id,r.guest,r.room));

            System.out.println(Thread.currentThread().getName()+" Confirmed "+r.guest+" -> "+id);

        }catch(Exception e){
            System.out.println("Booking Failed for "+r.guest+" : "+e.getMessage());
        }
    }

    String getReservation(String guest){
        return guestMap.get(guest);
    }
}

class CancellationService{
    BookingHistory history;
    Inventory inv;
    Stack<String> stack=new Stack<>();

    CancellationService(BookingHistory h,Inventory i){
        history=h;
        inv=i;
    }

    void cancel(String id){
        ReservationRecord r=history.find(id);

        if(r==null){
            System.out.println("Cancellation Failed: Not found");
            return;
        }

        if(r.status.equals("CANCELLED")){
            System.out.println("Cancellation Failed: Already cancelled");
            return;
        }

        stack.push(id);
        inv.increase(r.room);
        r.status="CANCELLED";

        System.out.println("Cancelled "+id);
    }

    void showStack(){
        System.out.println("\nRollback Stack: "+stack);
    }
}

class BookingProcessor extends Thread{
    BookingQueue queue;
    BookingService service;

    BookingProcessor(BookingQueue q,BookingService s,String name){
        super(name);
        queue=q;
        service=s;
    }

    public void run(){
        while(true){
            BookingRequest r=queue.get();
            if(r==null) break;
            service.allocate(r);
        }
    }
}

public class Reservation{
    public static void main(String[] args){

        Inventory inventory=new Inventory();
        BookingHistory history=new BookingHistory();
        BookingQueue queue=new BookingQueue();

        BookingService service=new BookingService(inventory,history);

        queue.add(new BookingRequest("Ash","Single Room"));
        queue.add(new BookingRequest("Sam","Suite Room"));
        queue.add(new BookingRequest("Yagyawalk","Suite Room"));
        queue.add(new BookingRequest("Rohit","Double Room"));
        queue.add(new BookingRequest("samm","Single Room"));
        queue.add(new BookingRequest("Sara","Suite Room"));
        queue.add(new BookingRequest("Test","VIP Room"));

        Thread t1=new BookingProcessor(queue,service,"Thread-1");
        Thread t2=new BookingProcessor(queue,service,"Thread-2");
        Thread t3=new BookingProcessor(queue,service,"Thread-3");

        t1.start();
        t2.start();
        t3.start();

        try{
            t1.join();
            t2.join();
            t3.join();
        }catch(Exception e){}

        CancellationService cancel=new CancellationService(history,inventory);

        String id=service.getReservation("Sam");
        cancel.cancel(id);

        cancel.showStack();
        history.show();
        inventory.show();
    }
}