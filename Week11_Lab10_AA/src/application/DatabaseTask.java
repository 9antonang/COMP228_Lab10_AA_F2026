package application;

public class DatabaseTask implements Runnable {

    private String taskName;

    public DatabaseTask(String taskName) {
        this.taskName = taskName;
    }

    @Override
    public void run() {

        try {

            System.out.println(
                    taskName +
                    " started on " +
                    Thread.currentThread().getName());

            Thread.sleep(2000);

            System.out.println(
                    taskName +
                    " completed");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}