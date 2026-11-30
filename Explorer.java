import java.awt.Robot;
import javax.lang.model.element.Element;
import uk.ac.warwick.dcs.maze.logic.IRobot;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Explorer
{
    
    private int pollRun = 0;
    private RobotData robotData;

    public void reset() {
        robotData.resetJunctionCounter();
    }
    
    public void controlRobot(IRobot robot) {
        // On the first move of the first run of a new maze
        
        if ((robot.getRuns() == 0) && (pollRun == 0)) {
            robotData = new RobotData();    //reset the data store
        }
            
        int exits = nonwallExits(robot);
        int direction = IRobot.AHEAD;
        
		switch (nonwallExits(robot)) {	//0 walls next to the robot means crossroad, and etc.
			case 1:	
				direction = deadEnd(robot);
                System.out.println("DE");
				break;
			case 2:
				direction = corridors(robot);
                System.out.println("CO");
				break;
			default:
				direction = junctions(robot);
                System.out.println("JC");

                JunctionRecorder newJunction = new JunctionRecorder(robot.getLocation().x, robot.getLocation().y, robot.getHeading());
                robotData.junctions[robotData.junctionCounter] = newJunction;
                
				break;
		}      
        
        robot.face(direction);
        if (exits > 2) {
            printJunction(robot);
            robotData.junctionCounter++;
        }

        pollRun++;  // Increment pollRun so that the data is not
                    // reset each time the robot moves
    }

    private int nonwallExits(IRobot robot) {
        int[] allDirections = {IRobot.AHEAD, IRobot.LEFT, IRobot.RIGHT, IRobot.BEHIND};
        int nonwalls = 0;	
        
		for (int i : allDirections) {
			if (robot.look(i) != IRobot.WALL) {
				nonwalls++;
			}
		}	
        return nonwalls;
    }
    private int passageExits(IRobot robot) {
        int[] allDirections = {IRobot.AHEAD, IRobot.LEFT, IRobot.RIGHT, IRobot.BEHIND};
        int passages = 0;	
        
		for (int i : allDirections) {
			if (robot.look(i) == IRobot.PASSAGE) {
				passages++;
			}
		}	
        return passages;
    }

    private int beenBeforeExits(IRobot robot) {
        int[] allDirections = {IRobot.AHEAD, IRobot.LEFT, IRobot.RIGHT, IRobot.BEHIND};
        int beenBeforeExits = 0;	
        
		for (int i : allDirections) {
			if (robot.look(i) == IRobot.BEENBEFORE) {
				beenBeforeExits++;
			}
		}	
        return beenBeforeExits;
    }

    private int deadEnd(IRobot robot) {
        return IRobot.BEHIND;
    }

    private int corridors(IRobot robot) {
        int direction = 0;
        int suitableDirections[] = {IRobot.AHEAD, IRobot.LEFT, IRobot.RIGHT};
        for (int i : suitableDirections) {
            if (robot.look(i) != IRobot.WALL) {
                direction = i;
            }
        }
        return direction;
    }

    private int junctions(IRobot robot) {
        int direction = 0;
        int directions[] = {IRobot.AHEAD, IRobot.LEFT, IRobot.RIGHT, IRobot.BEHIND};
        List<Integer> passages = new ArrayList<>(); 
        List<Integer> nonWalls = new ArrayList<>();
        for (int d : directions) {
            int square = robot.look(d);
            if (square == IRobot.PASSAGE) {
                passages.add(d);
            }
            if (square != IRobot.WALL) {
                nonWalls.add(d);
            }
        }

        List<Integer> choices = new ArrayList<>();
        if (passages.isEmpty()) {
            choices = nonWalls;
        }
        else {
            choices = passages;
        }
        return choices.get((int) (Math.random() * choices.size()));
    }
    

    private int crossroad(IRobot robot) {
         int direction = 0;
        int directions[] = {IRobot.AHEAD, IRobot.LEFT, IRobot.RIGHT, IRobot.BEHIND};
        List<Integer> passages = new ArrayList<>(); 
        List<Integer> nonWalls = new ArrayList<>();
        for (int d : directions) {
            int square = robot.look(d);
            if (square == IRobot.PASSAGE) {
                passages.add(d);
            }
            if (square != IRobot.WALL) {
                nonWalls.add(d);
            }
        }

        List<Integer> choices = new ArrayList<>();
        if (passages.isEmpty()) {
            choices = nonWalls;
        }
        else {
            choices = passages;
        }
        return choices.get((int) (Math.random() * choices.size()));
    }

    private void printJunction(IRobot robot) {
        int currentCounter = robotData.junctionCounter;
        String absDirection = "";
        switch (robot.getHeading()) {
        case IRobot.NORTH:	
            absDirection = "NORTH";
            break;
        case IRobot.EAST:
            absDirection = "EAST";
            break;
        case IRobot.WEST:
            absDirection = "WEST";
            break;
        case IRobot.SOUTH:
            absDirection = "SOUTH";
            break;
		}      

        System.out.println("Junction " + (currentCounter + 1) + " (x=" + robotData.junctions[currentCounter].getX() + ", y=" + robotData.junctions[currentCounter].getY() + ") Heading " + absDirection);
    }




    
    class RobotData {
        private static int maxJunctions = 10000;    //Max number likely to occur
        private JunctionRecorder[] junctions = new JunctionRecorder[maxJunctions];
        private int junctionCounter = 0;

        public void resetJunctionCounter() {
            junctionCounter = 0;
        }
    }

    class JunctionRecorder {
        private int juncX;
        private int juncY;
        private int arrivedFrom;

        public JunctionRecorder(int x, int y, int arrivedFrom) {
            this.juncX = x;
            this.juncY = y;
            this.arrivedFrom = arrivedFrom;
        }

        public int getX() { return juncX; }
        public int getY() { return juncY; }
        public int getArrivedFrom() { return arrivedFrom; }
    }
    
}
