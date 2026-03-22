import java.util.*;

class InvalidBookingException extends Exception{
    InvalidBookingException(String m){super(m);}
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

class BookingHistory{
    List<ReservationRecord> list=new ArrayList<>();
    void add(ReservationRecord r){list.add(r);}
    ReservationRecord find(String id){
        for(ReservationRecord r:list) if(r.id.equals(id)) return r;
        return null;
    }
    List<ReservationRecord> get(){return list;}
}

class BookingService{
    Map<String,Integer> inventory=new HashMap<>();
    Map<String,String> guestReservation=new HashMap<>();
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

    void validate(BookingRequest r)throws InvalidBookingException{
        if(!inventory.containsKey(r.room))
            throw new InvalidBookingException("Invalid room type "+r.room);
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
                guestReservation.put(r.guest,id);

                history.add(new ReservationRecord(id,r.guest,r.room));

                System.out.println("Confirmed "+r.guest+" -> "+id);

            }catch(Exception e){
                System.out.println("Booking Failed for "+r.guest+" : "+e.getMessage());
            }
        }
    }

    String getReservation(String guest){return guestReservation.get(guest);}

    void showInventory(){
        System.out.println("\nInventory:");
        for(String k:inventory.keySet())
            System.out.println(k+" : "+inventory.get(k));
    }
}

class CancellationService{
    BookingHistory history;
    Map<String,Integer> inventory;
    Stack<String> rollbackStack=new Stack<>();

    CancellationService(BookingHistory h,Map<String,Integer> inv){
        history=h;
        inventory=inv;
    }

    void cancel(String reservationId){
        ReservationRecord r=history.find(reservationId);

        if(r==null){
            System.out.println("Cancellation Failed: Reservation not found");
            return;
        }

        if(r.status.equals("CANCELLED")){
            System.out.println("Cancellation Failed: Already cancelled");
            return;
        }

        rollbackStack.push(r.id);
        inventory.put(r.room,inventory.get(r.room)+1);
        r.status="CANCELLED";

        System.out.println("Cancelled Reservation "+r.id);
    }

    void showRollbackStack(){
        System.out.println("\nRollback Stack: "+rollbackStack);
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
}

public class Reservation{
    public static void main(String[] args){

        BookingHistory history=new BookingHistory();
        BookingService service=new BookingService(history);

        service.addRequest("Ash","Single Room");
        service.addRequest("Sam","Suite Room");
        service.addRequest("Yagyawalk","Double Room");

        service.process();

        CancellationService cancelService=
                new CancellationService(history,service.inventory);

        String id=service.getReservation("Sam");

        cancelService.cancel(id);
        cancelService.showRollbackStack();

        BookingReport report=new BookingReport(history);
        report.showHistory();

        service.showInventory();
    }
}