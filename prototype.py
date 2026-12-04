from rich.console import Console
from rich import print

console = Console()

"""
Classes proposed:
 - Bus
 - Operational Status
 - Technical Details
 - Maintenance
 - Bus Manager
 """

class Bus:
    def __init__(self) -> None:
        pass

class TechnicalDetails:
    def __init__(self) -> None:
        pass

    def addTD(self):
        pass

    def viewTD(self):
        pass
    
    def updateTD(self):
        pass

class BusManager:
    def __init__(self) -> None:
        pass

    def search_for_bus(self):
        pass

    def view_buses(self):
        pass

class MaintenanceRecord:
    def __init__(self) -> None:
        pass

    def record_maintenance(self):
        pass
    
    def view_maintenance_record(self):
        pass
    
    def view_maintenance_history(self):
        pass

    def updateOS(self):
        pass




menu = ["Add Bus Technical Details",
        "View Bus Technical Details",
        "Search For A Bus",
        "Update Bus Technical Details",
        "Update Operational Status",
        "Record Maintenance/Repairs",
        "View Maintenance History",
        "View All Buses",
        "View All Maintenance Records",
        "Exit"]


"""
Operational Workflow:

 - start app
 - Display main menu
 - User selects an operation
 - system processes the request
 - Display result or confirmation
 - Return to main menu
 - Exit when selected

"""