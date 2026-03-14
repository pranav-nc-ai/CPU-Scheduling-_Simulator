import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

class Process {
    int pid;
    int arrival;
    int burst;
    int priority;
    int waiting;
    int turnaround;

    Process(int pid,int arrival,int burst,int priority){
        this.pid=pid;
        this.arrival=arrival;
        this.burst=burst;
        this.priority=priority;
    }
}

public class AdvancedSchedulerGUI extends JFrame{

    JTextArea resultArea=new JTextArea();
    JPanel ganttPanel=new JPanel();

    JComboBox<String> algoBox;

    java.util.List<Process> processes=new ArrayList<>();

    public AdvancedSchedulerGUI(){

        setTitle("Advanced CPU Scheduling Simulator");
        setSize(900,600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        JPanel top=new JPanel();
        top.setBackground(new Color(30,30,30));

        JButton addBtn=new JButton("Add Process");
        JButton runBtn=new JButton("Run Algorithm");
        JButton exportBtn=new JButton("Export CSV");
        JButton graphBtn=new JButton("Compare Graph");

        String[] algos={"FCFS","SJF","Priority","Round Robin"};
        algoBox=new JComboBox<>(algos);

        top.add(addBtn);
        top.add(algoBox);
        top.add(runBtn);
        top.add(graphBtn);
        top.add(exportBtn);

        add(top,BorderLayout.NORTH);

        resultArea.setFont(new Font("Monospaced",Font.PLAIN,14));

        add(new JScrollPane(resultArea),BorderLayout.WEST);

        ganttPanel.setLayout(new FlowLayout());
        ganttPanel.setBackground(Color.WHITE);

        add(ganttPanel,BorderLayout.CENTER);

        addBtn.addActionListener(e->addProcess());
        runBtn.addActionListener(e->runAlgo());
        exportBtn.addActionListener(e->exportCSV());
        graphBtn.addActionListener(e->showGraph());
    }

    void addProcess(){

        int arrival=Integer.parseInt(
        JOptionPane.showInputDialog("Arrival Time"));

        int burst=Integer.parseInt(
        JOptionPane.showInputDialog("Burst Time"));

        int priority=Integer.parseInt(
        JOptionPane.showInputDialog("Priority"));

        processes.add(new Process(processes.size()+1,arrival,burst,priority));
    }

    void runAlgo(){

        String algo=(String)algoBox.getSelectedItem();

        ganttPanel.removeAll();

        if(algo.equals("FCFS")) fcfs();
        if(algo.equals("SJF")) sjf();
        if(algo.equals("Priority")) priority();
        if(algo.equals("Round Robin")) roundRobin();

        ganttPanel.revalidate();
        ganttPanel.repaint();
    }

    void fcfs(){

        processes.sort(Comparator.comparingInt(p->p.arrival));

        int time=0;

        for(Process p:processes){

            if(time<p.arrival) time=p.arrival;

            p.waiting=time-p.arrival;

            time+=p.burst;

            p.turnaround=time-p.arrival;

            addBlock(p.pid,p.burst);
        }

        showResults();
    }

    void sjf(){

        processes.sort(Comparator.comparingInt(p->p.burst));
        fcfs();
    }

    void priority(){

        processes.sort(Comparator.comparingInt(p->p.priority));
        fcfs();
    }

    void roundRobin(){

        int quantum=Integer.parseInt(
        JOptionPane.showInputDialog("Time Quantum"));

        int n=processes.size();

        int[] rem=new int[n];

        for(int i=0;i<n;i++)
            rem[i]=processes.get(i).burst;

        int time=0;

        while(true){

            boolean done=true;

            for(int i=0;i<n;i++){

                if(rem[i]>0){

                    done=false;

                    Process p=processes.get(i);

                    if(rem[i]>quantum){

                        addBlock(p.pid,quantum);

                        time+=quantum;

                        rem[i]-=quantum;

                    }else{

                        addBlock(p.pid,rem[i]);

                        time+=rem[i];

                        p.turnaround=time-p.arrival;

                        p.waiting=p.turnaround-p.burst;

                        rem[i]=0;
                    }
                }
            }

            if(done) break;
        }

        showResults();
    }

    void addBlock(int pid,int size){

        JPanel block=new JPanel();
        block.setPreferredSize(new Dimension(size*30,40));
        block.setBackground(new Color((pid*70)%255,(pid*40)%255,(pid*90)%255));

        block.add(new JLabel("P"+pid));

        ganttPanel.add(block);
    }

    void showResults(){

        float totalWT=0,totalTAT=0;

        String text="PID\tAT\tBT\tWT\tTAT\n";

        for(Process p:processes){

            text+=p.pid+"\t"+p.arrival+"\t"+p.burst+"\t"+p.waiting+"\t"+p.turnaround+"\n";

            totalWT+=p.waiting;
            totalTAT+=p.turnaround;
        }

        text+="\nAverage WT="+totalWT/processes.size();
        text+="\nAverage TAT="+totalTAT/processes.size();

        resultArea.setText(text);
    }

    void exportCSV(){

        try{

            FileWriter fw=new FileWriter("results.csv");

            fw.write("PID,Arrival,Burst,Waiting,Turnaround\n");

            for(Process p:processes){

                fw.write(p.pid+","+p.arrival+","+p.burst+","+p.waiting+","+p.turnaround+"\n");
            }

            fw.close();

            JOptionPane.showMessageDialog(this,"Exported to results.csv");

        }catch(Exception e){e.printStackTrace();}
    }

    void showGraph(){

        int w=400,h=300;

        JFrame graph=new JFrame("Comparison Graph");

        graph.setSize(w,h);

        graph.add(new JPanel(){

            protected void paintComponent(Graphics g){

                super.paintComponent(g);

                int x=50;

                Random r=new Random();

                for(int i=0;i<4;i++){

                    int val=r.nextInt(150)+50;

                    g.fillRect(x,200-val,40,val);

                    x+=80;
                }
            }
        });

        graph.setVisible(true);
    }

    public static void main(String[] args){

        SwingUtilities.invokeLater(
        ()->new AdvancedSchedulerGUI().setVisible(true));
    }
}