package railease;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** RailEase desktop UI. Intentionally kept in one UI class for a student-friendly project. */
public class RailEaseApp extends JFrame {
    private final Color navy = new Color(25, 45, 58), teal = new Color(25, 150, 140),
            pale = new Color(244, 247, 249);
    private final BookingManager manager = new BookingManager();
    private DefaultTableModel trainModel, historyModel;
    private JTable trainTable, historyTable;
    private JTextField fromField, toField, keywordField, maxFareField;
    private JComboBox<String> sortBox;
    private JLabel countLabel;

    public RailEaseApp() {
        super("RailEase | Railway Ticket Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setSize(1150, 720);
        setMinimumSize(new Dimension(950, 600)); setLocationRelativeTo(null);
        getContentPane().setBackground(pale); setLayout(new BorderLayout());
        add(header(), BorderLayout.NORTH); add(tabs(), BorderLayout.CENTER);
        refreshHistory(); refreshTrains();
    }

    private JPanel header() {
        JPanel p=new JPanel(new BorderLayout()); p.setBackground(navy); p.setBorder(new EmptyBorder(18,28,18,28));
        JPanel brand=new JPanel(new GridLayout(2,1,0,4)); brand.setOpaque(false);
        JLabel name=new JLabel("RailEase"); name.setForeground(Color.WHITE); name.setFont(new Font("SansSerif",Font.BOLD,28));
        JLabel sub=new JLabel("TICKET MANAGEMENT SYSTEM"); sub.setForeground(new Color(180,205,215));
        sub.setFont(new Font("SansSerif",Font.PLAIN,11)); brand.add(name); brand.add(sub);
        countLabel=new JLabel("0 BOOKINGS"); countLabel.setForeground(new Color(120,225,210)); countLabel.setFont(new Font("SansSerif",Font.BOLD,13));
        p.add(brand,BorderLayout.WEST); p.add(countLabel,BorderLayout.EAST); return p;
    }
    private JTabbedPane tabs() {
        JTabbedPane t=new JTabbedPane(); t.setFont(new Font("SansSerif",Font.BOLD,13));
        t.addTab("  Search & Book  ",searchPage()); t.addTab("  Booking History  ",historyPage()); t.addTab("  Admin: Trains  ",adminPage()); return t;
    }
    private JPanel searchPage() {
        JPanel page=page(); page.setLayout(new BorderLayout(0,14)); page.add(title("Find your journey","Filter the demo timetable, choose an available seat, and book."),BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,12)); body.setOpaque(false);
        JPanel filters=card(); filters.setLayout(new GridLayout(2,5,9,7));
        fromField=field(); toField=field(); keywordField=field(); maxFareField=field(); maxFareField.setText("999999");
        sortBox=new JComboBox<>(new String[]{"Default order","Fare: low to high","Fare: high to low","Departure"});
        filters.add(fieldBox("FROM",fromField)); filters.add(fieldBox("TO",toField)); filters.add(fieldBox("TRAIN / NUMBER",keywordField));
        filters.add(fieldBox("MAX FARE (₹)",maxFareField)); filters.add(fieldBox("SORT BY",sortBox));
        JButton search=primary("Apply filters"); search.addActionListener(e->applySearch());
        JButton reset=secondary("Reset"); reset.addActionListener(e->{fromField.setText("");toField.setText("");keywordField.setText("");maxFareField.setText("999999");sortBox.setSelectedIndex(0);refreshTrains();});
        filters.add(search); filters.add(reset); body.add(filters,BorderLayout.NORTH);
        trainModel=model(new String[]{"Train No.","Train Name","From","To","Departs","Arrives","Fare ₹","Seats left"});
        trainTable=table(trainModel); body.add(new JScrollPane(trainTable),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT)); actions.setOpaque(false);
        JButton book=primary("Book selected train"); book.addActionListener(e->bookSelected()); actions.add(book); body.add(actions,BorderLayout.SOUTH);
        page.add(body,BorderLayout.CENTER); return page;
    }
    private JPanel historyPage() {
        JPanel page=page(); page.setLayout(new BorderLayout(0,14)); page.add(title("Booking history","Confirmed, waiting-list and cancelled tickets are retained here."),BorderLayout.NORTH);
        historyModel=model(new String[]{"PNR","Passenger","Train","Route","Journey date","Seats","Status","Fare ₹"});
        historyTable=table(historyModel); page.add(new JScrollPane(historyTable),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT)); actions.setOpaque(false);
        JButton refresh=secondary("Refresh"); refresh.addActionListener(e->refreshHistory());
        JButton ticket=primary("View / Save / Print ticket"); ticket.addActionListener(e->ticketSelected());
        JButton cancel=secondary("Cancel selected"); cancel.addActionListener(e->cancelSelected());
        actions.add(refresh); actions.add(ticket); actions.add(cancel); page.add(actions,BorderLayout.SOUTH); return page;
    }
    private JPanel adminPage() {
        JPanel page=page(); page.setLayout(new BorderLayout(0,14)); page.add(title("Train administration","Manage the local sample timetable. No real railway data is connected."),BorderLayout.NORTH);
        DefaultTableModel adminModel=model(new String[]{"Number","Name","From","To","Departure","Arrival","Fare","Capacity"});
        JTable adminTable=table(adminModel);
        Runnable refresh=()->{adminModel.setRowCount(0);for(Train t:manager.getTrains())adminModel.addRow(new Object[]{t.getNumber(),t.getName(),t.getSource(),t.getDestination(),t.getDeparture(),t.getArrival(),t.getFare(),t.getSeatCapacity()});};
        refresh.run(); page.add(new JScrollPane(adminTable),BorderLayout.CENTER);
        JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT)); buttons.setOpaque(false);
        JButton add=primary("Add train"); add.addActionListener(e->{Train t=trainForm(null);if(t!=null)try{manager.addTrain(t);refresh.run();refreshTrains();}catch(Exception ex){message(ex.getMessage(),JOptionPane.WARNING_MESSAGE);}});
        JButton edit=secondary("Edit selected"); edit.addActionListener(e->{int r=adminTable.getSelectedRow();if(r<0){message("Select a train first.",JOptionPane.WARNING_MESSAGE);return;}String no=adminModel.getValueAt(adminTable.convertRowIndexToModel(r),0).toString();Train old=manager.findTrain(no);Train t=trainForm(old);if(t!=null)try{manager.updateTrain(t);refresh.run();refreshTrains();}catch(Exception ex){message(ex.getMessage(),JOptionPane.WARNING_MESSAGE);}});
        JButton remove=secondary("Remove selected"); remove.addActionListener(e->{int r=adminTable.getSelectedRow();if(r<0){message("Select a train first.",JOptionPane.WARNING_MESSAGE);return;}String no=adminModel.getValueAt(adminTable.convertRowIndexToModel(r),0).toString();if(JOptionPane.showConfirmDialog(this,"Remove train "+no+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)try{manager.removeTrain(no);refresh.run();refreshTrains();}catch(Exception ex){message(ex.getMessage(),JOptionPane.WARNING_MESSAGE);}});
        buttons.add(add);buttons.add(edit);buttons.add(remove);page.add(buttons,BorderLayout.SOUTH);return page;
    }

    private Train trainForm(Train old) {
        JTextField[] f=new JTextField[8];String[] labels={"Train number","Train name","Source","Destination","Departure (HH:MM)","Arrival (HH:MM)","Fare","Seat capacity"};
        String[] vals=old==null?new String[]{"","","","","","","500","10"}:new String[]{old.getNumber(),old.getName(),old.getSource(),old.getDestination(),old.getDeparture(),old.getArrival(),String.valueOf(old.getFare()),String.valueOf(old.getSeatCapacity())};
        JPanel form=new JPanel(new GridLayout(8,2,7,7));for(int i=0;i<f.length;i++){f[i]=field();f[i].setText(vals[i]);form.add(new JLabel(labels[i]+":"));form.add(f[i]);}
        if(JOptionPane.showConfirmDialog(this,form,old==null?"Add train":"Edit train",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return null;
        try {if(java.util.Arrays.stream(f).anyMatch(x->x.getText().trim().isEmpty()))throw new IllegalArgumentException("All fields are required.");
            double fare=Double.parseDouble(f[6].getText().trim());int cap=Integer.parseInt(f[7].getText().trim());if(fare<=0||cap<=0)throw new IllegalArgumentException("Fare and capacity must be positive.");
            return new Train(f[0].getText().trim(),f[1].getText().trim(),f[2].getText().trim(),f[3].getText().trim(),f[4].getText().trim(),f[5].getText().trim(),fare,cap);
        }catch(Exception ex){message("Please check the train details: "+ex.getMessage(),JOptionPane.WARNING_MESSAGE);return null;}
    }

    private void applySearch() {
        try {double max=Double.parseDouble(maxFareField.getText().trim());List<Train> results=manager.search(fromField.getText().trim(),toField.getText().trim(),keywordField.getText().trim(),max,sortBox.getSelectedItem().toString());
            trainModel.setRowCount(0);for(Train t:results)trainModel.addRow(trainRow(t));
        }catch(NumberFormatException ex){message("Maximum fare must be a number.",JOptionPane.WARNING_MESSAGE);}
    }
    private void refreshTrains(){if(trainModel==null)return;trainModel.setRowCount(0);for(Train t:manager.getTrains())trainModel.addRow(trainRow(t));}
    private Object[] trainRow(Train t){return new Object[]{t.getNumber(),t.getName(),t.getSource(),t.getDestination(),t.getDeparture(),t.getArrival(),String.format("%.0f",t.getFare()),manager.availableSeats(t,LocalDate.now().plusDays(1)).size()+" / "+t.getSeatCapacity()};}

    private void bookSelected() {
        int row=trainTable.getSelectedRow();if(row<0){message("Select a train from the results.",JOptionPane.WARNING_MESSAGE);return;}
        String number=trainModel.getValueAt(trainTable.convertRowIndexToModel(row),0).toString();Train train=manager.findTrain(number);if(train==null)return;
        JTextField name=field(),phone=field(),date=field();date.setText(LocalDate.now().plusDays(1).toString());
        JSpinner seatSpinner=new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, train.getSeatCapacity()), 1));
        JPanel form=new JPanel(new GridLayout(0,2,8,8));form.add(new JLabel("Passenger name:"));form.add(name);form.add(new JLabel("Phone (10 digits):"));form.add(phone);form.add(new JLabel("Journey date (YYYY-MM-DD):"));form.add(date);form.add(new JLabel("Number of seats:"));form.add(seatSpinner);
        LocalDate journey;int count;try{if(JOptionPane.showConfirmDialog(this,form,"Passenger details • "+train.getName(),JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
            journey=LocalDate.parse(date.getText().trim());if(journey.isBefore(LocalDate.now()))throw new IllegalArgumentException("Journey date cannot be in the past.");
            if(name.getText().trim().isEmpty()||!phone.getText().trim().matches("\\d{10}"))throw new IllegalArgumentException("Enter passenger name and a valid 10-digit phone number.");
            count=(Integer)seatSpinner.getValue();if(count<1||count>train.getSeatCapacity())throw new IllegalArgumentException("Number of seats must be between 1 and "+train.getSeatCapacity()+".");
        }catch(DateTimeParseException ex){message("Use date format YYYY-MM-DD.",JOptionPane.WARNING_MESSAGE);return;}catch(IllegalArgumentException ex){message(ex.getMessage(),JOptionPane.WARNING_MESSAGE);return;}
        List<String> available=manager.availableSeats(train,journey);java.util.List<String> chosenSeats=new java.util.ArrayList<>();
        if(available.size()>=count){
            JList<String> seatList=new JList<>(available.toArray(new String[0]));
            seatList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            seatList.setVisibleRowCount(Math.min(8, available.size()));
            int[] defaultIndices=new int[count];for(int i=0;i<count;i++)defaultIndices[i]=i;seatList.setSelectedIndices(defaultIndices);
            JPanel seatPanel=new JPanel(new BorderLayout(0,8));
            JLabel instruct=new JLabel(count==1?"Choose 1 available seat:":"Select "+count+" seats (Hold Ctrl to select multiple):");
            instruct.setFont(new Font("SansSerif",Font.BOLD,12));
            seatPanel.add(instruct,BorderLayout.NORTH);seatPanel.add(new JScrollPane(seatList),BorderLayout.CENTER);
            while(true){
                if(JOptionPane.showConfirmDialog(this,seatPanel,"Choose "+count+" Seat(s) • "+train.getName(),JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
                java.util.List<String> selected=seatList.getSelectedValuesList();
                if(selected.size()!=count){message("Please select exactly "+count+" seat(s). Currently selected: "+selected.size(),JOptionPane.WARNING_MESSAGE);continue;}
                chosenSeats=selected;break;
            }
        }
        try{Booking b=manager.book(name.getText().trim(),phone.getText().trim(),train,journey,count,chosenSeats);refreshHistory();refreshTrains();
            if(b.getStatus().equals(Booking.WAITING))message("Not enough seats available ("+available.size()+" remaining).\nAdded to waiting list #"+b.getWaitlistNumber()+" for "+count+" seat(s).\nPNR: "+b.getPnr(),JOptionPane.INFORMATION_MESSAGE);
            else {message("Booking confirmed!\nPNR: "+b.getPnr()+"\nSeats: "+b.getSeatNumber()+"\nTotal fare: ₹"+String.format("%.2f",b.getTotalFare()),JOptionPane.INFORMATION_MESSAGE);showTicket(b);}
        }catch(Exception ex){message("Booking could not be completed: "+ex.getMessage(),JOptionPane.ERROR_MESSAGE);}
    }
    private void refreshHistory(){if(historyModel==null)return;historyModel.setRowCount(0);for(Booking b:manager.getHistory()){Train t=manager.findTrain(b.getTrainNumber());String train=t==null?b.getTrainNumber():t.getName();String route=t==null?"—":t.getSource()+" → "+t.getDestination();historyModel.addRow(new Object[]{b.getPnr(),b.getPassengerName(),train,route,b.getJourneyDate(),b.getSeatNumber(),b.getStatus(),String.format("%.0f",b.getTotalFare())});}if(countLabel!=null)countLabel.setText(manager.getHistory().size()+" BOOKING RECORDS");}
    private Booking selectedBooking(){int r=historyTable.getSelectedRow();if(r<0){message("Select a booking first.",JOptionPane.WARNING_MESSAGE);return null;}String pnr=historyModel.getValueAt(historyTable.convertRowIndexToModel(r),0).toString();for(Booking b:manager.getHistory())if(b.getPnr().equals(pnr))return b;return null;}
    private void cancelSelected(){Booking b=selectedBooking();if(b==null)return;if(b.getStatus().equals(Booking.CANCELLED)){message("This ticket is already cancelled.",JOptionPane.INFORMATION_MESSAGE);return;}if(JOptionPane.showConfirmDialog(this,"Cancel ticket "+b.getPnr()+"?","Confirm cancellation",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try{manager.cancel(b.getPnr());refreshHistory();refreshTrains();message("Ticket cancelled. If a seat was released, the next waiting passenger was promoted automatically.",JOptionPane.INFORMATION_MESSAGE);}catch(IOException ex){message("Could not save cancellation.",JOptionPane.ERROR_MESSAGE);}}
    private void ticketSelected(){Booking b=selectedBooking();if(b!=null)showTicket(b);}
    private String ticketText(Booking b){Train t=manager.findTrain(b.getTrainNumber());return "RAILEASE • E-TICKET\n========================================\nPNR              : "+b.getPnr()+"\nPassenger        : "+b.getPassengerName()+"\nContact          : "+b.getPhone()+"\nTrain            : "+(t==null?b.getTrainNumber():t.getNumber()+" - "+t.getName())+"\nRoute            : "+(t==null?"—":t.getSource()+" to "+t.getDestination())+"\nJourney date     : "+b.getJourneyDate()+"\nDeparture        : "+(t==null?"—":t.getDeparture())+"\nSeats            : "+b.getSeatNumber()+"\nTicket status    : "+b.getStatus()+(b.getStatus().equals(Booking.WAITING)?" (Queue "+b.getWaitlistNumber()+")":"")+"\nPassenger count  : "+b.getPassengerCount()+"\nTotal fare       : ₹"+String.format("%.2f",b.getTotalFare())+"\n========================================\nDemo ticket only • Not valid for actual travel";}
    private void showTicket(Booking b){JTextArea area=new JTextArea(ticketText(b),19,48);area.setEditable(false);area.setFont(new Font(Font.MONOSPACED,Font.PLAIN,13));JScrollPane pane=new JScrollPane(area);Object[] options={"Save ticket","Print","Close"};int choice=JOptionPane.showOptionDialog(this,pane,"RailEase E-Ticket",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,options,options[0]);if(choice==0){JFileChooser chooser=new JFileChooser();chooser.setSelectedFile(new File("RailEase_Ticket_"+b.getPnr()+".txt"));if(chooser.showSaveDialog(this)==JFileChooser.APPROVE_OPTION)try(Writer w=new FileWriter(chooser.getSelectedFile())){w.write(ticketText(b));message("Ticket saved successfully.",JOptionPane.INFORMATION_MESSAGE);}catch(IOException ex){message("Could not save ticket.",JOptionPane.ERROR_MESSAGE);}}else if(choice==1)try{area.print();}catch(Exception ex){message("Printing was not completed: "+ex.getMessage(),JOptionPane.ERROR_MESSAGE);}}

    private JPanel page(){JPanel p=new JPanel(new BorderLayout());p.setBackground(pale);p.setBorder(new EmptyBorder(22,26,22,26));return p;}
    private JPanel card(){JPanel p=new JPanel(new GridLayout(2,5,8,7));p.setBackground(Color.WHITE);p.setBorder(new EmptyBorder(12,12,12,12));return p;}
    private JPanel title(String heading,String sub){JPanel p=new JPanel(new GridLayout(2,1,0,5));p.setOpaque(false);JLabel h=new JLabel(heading);h.setFont(new Font("SansSerif",Font.BOLD,23));h.setForeground(navy);JLabel s=new JLabel(sub);s.setForeground(new Color(105,118,128));p.add(h);p.add(s);return p;}
    private JTextField field(){JTextField f=new JTextField(12);f.setFont(new Font("SansSerif",Font.PLAIN,13));f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(215,224,229)),new EmptyBorder(7,8,7,8)));return f;}
    private JPanel fieldBox(String label,JComponent input){JPanel p=new JPanel(new BorderLayout(0,5));p.setOpaque(false);JLabel l=new JLabel(label);l.setFont(new Font("SansSerif",Font.BOLD,10));l.setForeground(new Color(95,110,120));p.add(l,BorderLayout.NORTH);p.add(input,BorderLayout.CENTER);return p;}
    private DefaultTableModel model(String[] cols){return new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};}
    private JTable table(DefaultTableModel m){JTable t=new JTable(m);t.setRowHeight(31);t.setFont(new Font("SansSerif",Font.PLAIN,12));t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,11));t.getTableHeader().setBackground(new Color(231,238,241));t.getTableHeader().setForeground(navy);t.setSelectionBackground(new Color(204,239,234));t.setGridColor(new Color(235,239,242));t.setFillsViewportHeight(true);return t;}
    private JButton primary(String text){JButton b=new JButton(text);b.setBackground(teal);b.setForeground(Color.WHITE);b.setFocusPainted(false);b.setFont(new Font("SansSerif",Font.BOLD,12));b.setBorder(new EmptyBorder(9,14,9,14));return b;}
    private JButton secondary(String text){JButton b=new JButton(text);b.setBackground(Color.WHITE);b.setForeground(navy);b.setFocusPainted(false);b.setFont(new Font("SansSerif",Font.BOLD,12));return b;}
    private void message(String s,int type){JOptionPane.showMessageDialog(this,s,"RailEase",type);}
    public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}new RailEaseApp().setVisible(true);});}
}
