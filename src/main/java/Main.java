void main() {
    FSStatLib lib = new FSStatLib();
    FSStatController controller = new FSStatController(lib);
    FSStatGUI gui = new FSStatGUI(controller);
    controller.setView(gui);
    gui.display();
}