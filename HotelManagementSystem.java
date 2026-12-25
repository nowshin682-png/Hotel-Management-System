import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class HotelManagementSystem extends JFrame {
    private static final Color NAVY = new Color(24, 36, 58);
    private static final Color BLUE = new Color(53, 111, 220);
    private static final Color BG = new Color(244, 247, 251);
    private static final Color TEXT = new Color(39, 51, 72);
    private final JPanel content = new JPanel(new BorderLayout());
    private final List<Customer> customers = Store.load("customers.dat");
    private final List<Room> rooms = Store.load("rooms.dat");
    private final List<Booking> bookings = Store.load("bookings.dat");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new HotelManagementSystem().setVisible(true);
        });
    }

    public HotelManagementSystem() {
        setTitle("Haven Hotel | Management System");
        setSize(1180, 740);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        content.setBackground(BG);
        add(content, BorderLayout.CENTER);
        showDashboard();
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(225, 0));
        side.setBackground(NAVY);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("  HAVEN HOTEL");
        brand.setForeground(Color.WHITE); brand.setFont(new Font("Segoe UI", Font.BOLD, 21));
        brand.setBorder(new EmptyBorder(28, 12, 34, 8));
        side.add(brand);
        JLabel section = new JLabel("  MAIN MENU");
        section.setForeground(new Color(155, 169, 191)); section.setFont(new Font("Segoe UI", Font.BOLD, 11));
        section.setBorder(new EmptyBorder(0, 18, 12, 0)); side.add(section);
        addNav(side, "▦   Dashboard", this::showDashboard);
        addNav(side, "♙   Customers", () -> showCustomers());
        addNav(side, "▣   Room Management", () -> showRooms());
        addNav(side, "▤   Bookings", () -> showBookings());
        side.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("  Hotel Management System");
        footer.setForeground(new Color(155,169,191)); footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setBorder(new EmptyBorder(15, 10, 24, 5)); side.add(footer);
        return side;
    }

    private void addNav(JPanel side, String label, Runnable action) {
        JButton b = new JButton(label); b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(225, 48)); b.setPreferredSize(new Dimension(225, 48));
        b.setForeground(new Color(225,232,242)); b.setBackground(NAVY);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14)); b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(0, 22, 0, 8)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run()); side.add(b);
    }

    private void setPage(String title, String subtitle, JComponent body) {
        content.removeAll();
        JPanel page = new JPanel(new BorderLayout(0, 18)); page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 32, 28, 32));
        JPanel heading = new JPanel(); heading.setOpaque(false); heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel h = new JLabel(title); h.setFont(new Font("Segoe UI", Font.BOLD, 27)); h.setForeground(TEXT);
        JLabel s = new JLabel(subtitle); s.setFont(new Font("Segoe UI", Font.PLAIN, 13)); s.setForeground(new Color(119,132,151));
        heading.add(h); heading.add(Box.createVerticalStrut(5)); heading.add(s);
        page.add(heading, BorderLayout.NORTH); page.add(body, BorderLayout.CENTER);
        content.add(page); content.revalidate(); content.repaint();
    }

    private JPanel whitePanel() {
        JPanel p = new JPanel(new BorderLayout(12,12)); p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(228,233,241)), new EmptyBorder(18,18,18,18)));
        return p;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.PLAIN, 12)); l.setForeground(new Color(93,106,126)); return l;
    }

    private JTextField field() {
        JTextField f = new JTextField(); f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(new CompoundBorder(new LineBorder(new Color(213,220,231)), new EmptyBorder(8,9,8,9)));
        return f;
    }

    private JButton button(String text, boolean primary) {
        JButton b = new JButton(text); b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(primary ? Color.WHITE : TEXT); b.setBackground(primary ? BLUE : new Color(239,243,249));
        b.setFocusPainted(false); b.setBorder(new EmptyBorder(9,15,9,15)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showDashboard() {
        JPanel body = new JPanel(new BorderLayout(0,18)); body.setOpaque(false);
        JPanel cards = new JPanel(new GridLayout(1,4,14,0)); cards.setOpaque(false);
        cards.add(statCard("TOTAL CUSTOMERS", String.valueOf(customers.size()), "Registered guests", new Color(53,111,220)));
        cards.add(statCard("TOTAL ROOMS", String.valueOf(rooms.size()), "Rooms in the hotel", new Color(25,155,125)));
        cards.add(statCard("AVAILABLE ROOMS", String.valueOf(rooms.stream().filter(r -> r.available).count()), "Ready for booking", new Color(219,145,45)));
        cards.add(statCard("TOTAL BOOKINGS", String.valueOf(bookings.size()), "All booking records", new Color(133,92,194)));
        body.add(cards, BorderLayout.NORTH);
        JPanel lower = new JPanel(new GridLayout(1,2,14,0)); lower.setOpaque(false);
        JPanel recent = whitePanel(); recent.add(sectionTitle("Recent Bookings"), BorderLayout.NORTH);
        String[] cols = {"Booking ID","Customer","Room","Status"}; DefaultTableModel m = readOnlyModel(cols);
        for (int i=Math.max(0,bookings.size()-6); i<bookings.size(); i++) { Booking b=bookings.get(i); m.addRow(new Object[]{b.id, customerName(b.customerId), roomNumber(b.roomId), b.status}); }
        recent.add(table(m), BorderLayout.CENTER);
        JPanel quick = whitePanel(); quick.add(sectionTitle("Quick Actions"), BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(3,1,0,12)); actions.setOpaque(false);
        JButton c=button("＋  Add New Customer",true), r=button("＋  Add New Room",false), bk=button("＋  Create Booking",false);
        c.addActionListener(e -> showCustomers()); r.addActionListener(e -> showRooms()); bk.addActionListener(e -> showBookings());
        actions.add(c); actions.add(r); actions.add(bk); quick.add(actions,BorderLayout.CENTER);
        lower.add(recent); lower.add(quick); body.add(lower,BorderLayout.CENTER);
        setPage("Dashboard", "Welcome back. Here's what's happening at your hotel today.", body);
    }

    private JPanel statCard(String title, String value, String note, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0,8)); p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(228,233,241)), new EmptyBorder(18,18,18,18)));
        JLabel t=new JLabel(title); t.setFont(new Font("Segoe UI",Font.BOLD,10)); t.setForeground(new Color(122,134,152));
        JLabel v=new JLabel(value); v.setFont(new Font("Segoe UI",Font.BOLD,31)); v.setForeground(TEXT);
        JLabel n=new JLabel(note); n.setFont(new Font("Segoe UI",Font.PLAIN,11)); n.setForeground(new Color(133,145,162));
        JPanel mid=new JPanel(new BorderLayout()); mid.setOpaque(false); mid.add(v,BorderLayout.CENTER);
        JPanel bar=new JPanel(); bar.setBackground(accent); bar.setPreferredSize(new Dimension(4,34)); mid.add(bar,BorderLayout.WEST);
        p.add(t,BorderLayout.NORTH); p.add(mid,BorderLayout.CENTER); p.add(n,BorderLayout.SOUTH); return p;
    }

    private JLabel sectionTitle(String text) { JLabel l=new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,16)); l.setForeground(TEXT); return l; }
    private DefaultTableModel readOnlyModel(String[] cols) { return new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c){return false;} }; }
    private JScrollPane table(DefaultTableModel model) {
        JTable t=new JTable(model); t.setRowHeight(30); t.setFont(new Font("Segoe UI",Font.PLAIN,12));
        t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,11)); t.getTableHeader().setBackground(new Color(244,247,251));
        t.setSelectionBackground(new Color(224,235,252)); t.setGridColor(new Color(237,240,245));
        return new JScrollPane(t);
    }

    private void showCustomers() {
        JTextField name=field(), phone=field(), email=field(), address=field(), search=field();
        DefaultTableModel model=readOnlyModel(new String[]{"ID","Customer Name","Phone","Email","Address"});
        JTable t=new JTable(model); styleTable(t);
        Runnable refresh=() -> { model.setRowCount(0); for(Customer c:customers) model.addRow(new Object[]{c.id,c.name,c.phone,c.email,c.address}); };
        JPanel form=whitePanel(); form.add(sectionTitle("Customer Information"),BorderLayout.NORTH);
        JPanel grid=new JPanel(new GridLayout(2,4,12,8)); grid.setOpaque(false);
        grid.add(label("FULL NAME"));grid.add(label("PHONE"));grid.add(label("EMAIL"));grid.add(label("ADDRESS"));
        grid.add(name);grid.add(phone);grid.add(email);grid.add(address); form.add(grid,BorderLayout.CENTER);
        JButton add=button("Add Customer",true), update=button("Update Selected",false), del=button("Delete Selected",false), clear=button("Clear",false), find=button("Search",false);
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); controls.setOpaque(false); controls.add(add);controls.add(update);controls.add(del);controls.add(clear);controls.add(search);controls.add(find); form.add(controls,BorderLayout.SOUTH);
        t.getSelectionModel().addListSelectionListener(e->{int row=t.getSelectedRow(); if(row>=0&&row<customers.size()){Customer c=customers.get(row);name.setText(c.name);phone.setText(c.phone);email.setText(c.email);address.setText(c.address);}});
        add.addActionListener(e->{if(name.getText().isBlank()||phone.getText().isBlank()){msg("Name and phone are required");return;} int id=nextCustomerId();customers.add(new Customer(id,name.getText().trim(),phone.getText().trim(),email.getText().trim(),address.getText().trim()));saveAll();refresh.run();clearFields(name,phone,email,address);});
        update.addActionListener(e->{int row=t.getSelectedRow();if(row<0){msg("Select a customer first");return;}Customer old=customers.get(row);old.name=name.getText().trim();old.phone=phone.getText().trim();old.email=email.getText().trim();old.address=address.getText().trim();saveAll();refresh.run();});
        del.addActionListener(e->{int row=t.getSelectedRow();if(row<0){msg("Select a customer first");return;}int id=customers.get(row).id;if(bookings.stream().anyMatch(b->b.customerId==id)){msg("This customer has booking records. Cancel or remove those bookings first.");return;}customers.remove(row);saveAll();refresh.run();clearFields(name,phone,email,address);});
        clear.addActionListener(e->{clearFields(name,phone,email,address,search);t.clearSelection();});
        find.addActionListener(e->{for(int i=0;i<customers.size();i++)if(customers.get(i).name.toLowerCase().contains(search.getText().toLowerCase())){t.setRowSelectionInterval(i,i);return;}msg("Customer not found");});
        refresh.run(); JPanel body=new JPanel(new BorderLayout(0,14));body.setOpaque(false);body.add(form,BorderLayout.NORTH);JPanel list=whitePanel();list.add(sectionTitle("Customer List"),BorderLayout.NORTH);list.add(new JScrollPane(t),BorderLayout.CENTER);body.add(list,BorderLayout.CENTER);
        setPage("Customer Management","Manage guest profiles and contact information.",body);
    }

    private void showRooms() {
        JTextField number=field(), price=field(), search=field(); JComboBox<RoomType> type=new JComboBox<>(RoomType.values()); JCheckBox available=new JCheckBox("Available",true);available.setOpaque(false);
        DefaultTableModel model=readOnlyModel(new String[]{"ID","Room No.","Room Type","Price / Night","Availability"});JTable t=new JTable(model);styleTable(t);
        Runnable refresh=()->{model.setRowCount(0);for(Room r:rooms)model.addRow(new Object[]{r.id,r.number,r.type,r.price,r.available?"Available":"Occupied"});};
        JPanel form=whitePanel();form.add(sectionTitle("Room Details"),BorderLayout.NORTH);JPanel grid=new JPanel(new GridLayout(2,4,12,8));grid.setOpaque(false);
        grid.add(label("ROOM NUMBER"));grid.add(label("ROOM TYPE"));grid.add(label("PRICE PER NIGHT"));grid.add(label("STATUS"));grid.add(number);grid.add(type);grid.add(price);grid.add(available);form.add(grid,BorderLayout.CENTER);
        JButton add=button("Add Room",true),update=button("Update Selected",false),del=button("Delete Selected",false),clear=button("Clear",false),find=button("Search",false);
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));controls.setOpaque(false);controls.add(add);controls.add(update);controls.add(del);controls.add(clear);controls.add(search);controls.add(find);form.add(controls,BorderLayout.SOUTH);
        t.getSelectionModel().addListSelectionListener(e->{int row=t.getSelectedRow();if(row>=0&&row<rooms.size()){Room r=rooms.get(row);number.setText(r.number);price.setText(String.valueOf(r.price));type.setSelectedItem(r.type);available.setSelected(r.available);}});
        add.addActionListener(e->saveRoom(-1,number,price,type,available,refresh));update.addActionListener(e->{int row=t.getSelectedRow();if(row<0){msg("Select a room first");return;}saveRoom(row,number,price,type,available,refresh);});
        del.addActionListener(e->{int row=t.getSelectedRow();if(row<0){msg("Select a room first");return;}int id=rooms.get(row).id;if(bookings.stream().anyMatch(b->b.roomId==id)){msg("This room has booking records. Remove those bookings first.");return;}rooms.remove(row);saveAll();refresh.run();clearFields(number,price,search);});
        clear.addActionListener(e->{clearFields(number,price,search);type.setSelectedIndex(0);available.setSelected(true);t.clearSelection();});
        find.addActionListener(e->{for(int i=0;i<rooms.size();i++)if(rooms.get(i).number.equalsIgnoreCase(search.getText().trim())){t.setRowSelectionInterval(i,i);return;}msg("Room not found");});
        refresh.run();JPanel body=new JPanel(new BorderLayout(0,14));body.setOpaque(false);body.add(form,BorderLayout.NORTH);JPanel list=whitePanel();list.add(sectionTitle("Room Inventory"),BorderLayout.NORTH);list.add(new JScrollPane(t),BorderLayout.CENTER);body.add(list,BorderLayout.CENTER);
        setPage("Room Management","Add rooms, set nightly rates and manage availability.",body);
    }

    private void saveRoom(int row,JTextField number,JTextField price,JComboBox<RoomType> type,JCheckBox available,Runnable refresh){
        double p;try{p=Double.parseDouble(price.getText().trim());}catch(Exception ex){msg("Enter a valid room price");return;}if(number.getText().isBlank()||p<=0){msg("Enter room number and a price greater than zero");return;}
        for(int i=0;i<rooms.size();i++)if(i!=row&&rooms.get(i).number.equalsIgnoreCase(number.getText().trim())){msg("Room number already exists");return;}
        if(row<0)rooms.add(new Room(nextRoomId(),number.getText().trim(),(RoomType)type.getSelectedItem(),p,available.isSelected()));else{Room r=rooms.get(row);r.number=number.getText().trim();r.type=(RoomType)type.getSelectedItem();r.price=p;r.available=available.isSelected();}
        saveAll();refresh.run();clearFields(number,price);
    }

    private void showBookings() {
        JComboBox<Customer> customer=new JComboBox<>(customers.toArray(new Customer[0]));JComboBox<Room> room=new JComboBox<>(rooms.toArray(new Room[0]));
        JSpinner checkIn=dateSpinner(),checkOut=dateSpinner();JComboBox<BookingStatus> status=new JComboBox<>(BookingStatus.values());JTextField search=field();
        DefaultTableModel model=readOnlyModel(new String[]{"ID","Customer","Room","Check-in","Check-out","Status"});JTable t=new JTable(model);styleTable(t);
        Runnable refresh=()->{customer.setModel(new DefaultComboBoxModel<>(customers.toArray(new Customer[0])));room.setModel(new DefaultComboBoxModel<>(rooms.toArray(new Room[0])));model.setRowCount(0);for(Booking b:bookings)model.addRow(new Object[]{b.id,customerName(b.customerId),roomNumber(b.roomId),fmt(b.checkIn),fmt(b.checkOut),b.status});};
        JPanel form=whitePanel();form.add(sectionTitle("Booking Details"),BorderLayout.NORTH);JPanel grid=new JPanel(new GridLayout(2,5,10,8));grid.setOpaque(false);
        grid.add(label("CUSTOMER"));grid.add(label("ROOM"));grid.add(label("CHECK-IN"));grid.add(label("CHECK-OUT"));grid.add(label("STATUS"));grid.add(customer);grid.add(room);grid.add(checkIn);grid.add(checkOut);grid.add(status);form.add(grid,BorderLayout.CENTER);
        JButton add=button("Create Booking",true),update=button("Update Selected",false),cancel=button("Cancel Booking",false),clear=button("Clear",false),find=button("Search",false);
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));controls.setOpaque(false);controls.add(add);controls.add(update);controls.add(cancel);controls.add(clear);controls.add(search);controls.add(find);form.add(controls,BorderLayout.SOUTH);
        t.getSelectionModel().addListSelectionListener(e->{int row=t.getSelectedRow();if(row>=0&&row<bookings.size()){Booking b=bookings.get(row);selectCustomer(customer,b.customerId);selectRoom(room,b.roomId);checkIn.setValue(b.checkIn);checkOut.setValue(b.checkOut);status.setSelectedItem(b.status);}});
        add.addActionListener(e->saveBooking(-1,customer,room,checkIn,checkOut,status,refresh));update.addActionListener(e->{int row=t.getSelectedRow();if(row<0){msg("Select a booking first");return;}saveBooking(row,customer,room,checkIn,checkOut,status,refresh);});
        cancel.addActionListener(e->{int row=t.getSelectedRow();if(row<0){msg("Select a booking first");return;}bookings.get(row).status=BookingStatus.CANCELLED;saveAll();refresh.run();});
        clear.addActionListener(e->{if(customer.getItemCount()>0)customer.setSelectedIndex(0);if(room.getItemCount()>0)room.setSelectedIndex(0);checkIn.setValue(new Date());checkOut.setValue(new Date(System.currentTimeMillis()+86400000L));status.setSelectedItem(BookingStatus.CONFIRMED);search.setText("");t.clearSelection();});
        find.addActionListener(e->{String q=search.getText().toLowerCase();for(int i=0;i<bookings.size();i++)if(customerName(bookings.get(i).customerId).toLowerCase().contains(q)){t.setRowSelectionInterval(i,i);return;}msg("Booking not found");});
        refresh.run();JPanel body=new JPanel(new BorderLayout(0,14));body.setOpaque(false);body.add(form,BorderLayout.NORTH);JPanel list=whitePanel();list.add(sectionTitle("Booking Records"),BorderLayout.NORTH);list.add(new JScrollPane(t),BorderLayout.CENTER);body.add(list,BorderLayout.CENTER);
        setPage("Booking Management","Create and track guest reservations and stay dates.",body);
    }

    private void saveBooking(int row,JComboBox<Customer> customer,JComboBox<Room> room,JSpinner in,JSpinner out,JComboBox<BookingStatus> status,Runnable refresh){
        Customer c=(Customer)customer.getSelectedItem();Room r=(Room)room.getSelectedItem();if(c==null||r==null){msg("Add at least one customer and one room before booking");return;}
        Date start=(Date)in.getValue(),end=(Date)out.getValue();if(!end.after(start)){msg("Check-out date must be after check-in date");return;}
        BookingStatus st=(BookingStatus)status.getSelectedItem();if(st!=BookingStatus.CANCELLED){if(!r.available){msg("This room is currently unavailable");return;}for(int i=0;i<bookings.size();i++){Booking b=bookings.get(i);if(i!=row&&b.roomId==r.id&&b.status!=BookingStatus.CANCELLED&&start.before(b.checkOut)&&b.checkIn.before(end)){msg("This room is already booked for the selected dates");return;}}}
        if(row<0)bookings.add(new Booking(nextBookingId(),c.id,r.id,start,end,st));else{Booking b=bookings.get(row);b.customerId=c.id;b.roomId=r.id;b.checkIn=start;b.checkOut=end;b.status=st;}
        saveAll();refresh.run();
    }

    private JSpinner dateSpinner(){JSpinner s=new JSpinner(new SpinnerDateModel(new Date(),null,null,Calendar.DAY_OF_MONTH));s.setEditor(new JSpinner.DateEditor(s,"dd MMM yyyy"));return s;}
    private void styleTable(JTable t){t.setRowHeight(30);t.setFont(new Font("Segoe UI",Font.PLAIN,12));t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,11));t.getTableHeader().setBackground(new Color(244,247,251));t.setSelectionBackground(new Color(224,235,252));t.setGridColor(new Color(237,240,245));}
    private void selectCustomer(JComboBox<Customer> box,int id){for(int i=0;i<box.getItemCount();i++)if(box.getItemAt(i).id==id){box.setSelectedIndex(i);return;}}
    private void selectRoom(JComboBox<Room> box,int id){for(int i=0;i<box.getItemCount();i++)if(box.getItemAt(i).id==id){box.setSelectedIndex(i);return;}}
    private String customerName(int id){for(Customer c:customers)if(c.id==id)return c.name;return "Unknown";}
    private String roomNumber(int id){for(Room r:rooms)if(r.id==id)return r.number;return "Unknown";}
    private int nextCustomerId(){return customers.stream().mapToInt(c->c.id).max().orElse(0)+1;}
    private int nextRoomId(){return rooms.stream().mapToInt(r->r.id).max().orElse(0)+1;}
    private int nextBookingId(){return bookings.stream().mapToInt(b->b.id).max().orElse(0)+1;}
    private String fmt(Date d){return new SimpleDateFormat("dd MMM yyyy").format(d);}
    private void saveAll(){Store.save("customers.dat",customers);Store.save("rooms.dat",rooms);Store.save("bookings.dat",bookings);}
    private void clearFields(JTextField... fields){for(JTextField f:fields)f.setText("");}
    private void msg(String text){JOptionPane.showMessageDialog(this,text,"Haven Hotel",JOptionPane.INFORMATION_MESSAGE);}

    enum RoomType { STANDARD, DELUXE, SUITE }
    enum BookingStatus { CONFIRMED, PENDING, CANCELLED }
    static class Customer implements Serializable {private static final long serialVersionUID=1L;int id;String name,phone,email,address;Customer(int i,String n,String p,String e,String a){id=i;name=n;phone=p;email=e;address=a;}public String toString(){return name+" ("+phone+")";}}
    static class Room implements Serializable {private static final long serialVersionUID=1L;int id;String number;RoomType type;double price;boolean available;Room(int i,String n,RoomType t,double p,boolean a){id=i;number=n;type=t;price=p;available=a;}public String toString(){return "Room "+number+" - "+type;}}
    static class Booking implements Serializable {private static final long serialVersionUID=1L;int id,customerId,roomId;Date checkIn,checkOut;BookingStatus status;Booking(int i,int c,int r,Date in,Date out,BookingStatus s){id=i;customerId=c;roomId=r;checkIn=in;checkOut=out;status=s;}}
    static class Store {
        static <T> List<T> load(String file){File f=new File(file);if(!f.exists())return new ArrayList<>();try(ObjectInputStream in=new ObjectInputStream(new FileInputStream(f))){return (List<T>)in.readObject();}catch(Exception e){return new ArrayList<>();}}
        static void save(String file,Object data){try(ObjectOutputStream out=new ObjectOutputStream(new FileOutputStream(file))){out.writeObject(data);}catch(IOException e){JOptionPane.showMessageDialog(null,"Could not save data file: "+file);}}
    }
}
