
package business;

import model.Reporter;
import model.Emergency;

public class ReporterService {

    private EmergencyService emergencyService;

    public ReporterService(EmergencyService emergencyService) {
        this.emergencyService = emergencyService;
    }

    // Submit an emergency on behalf of a reporter.
    public Emergency submitEmergency(Reporter reporter,
                                     Emergency emergency) {

        if (reporter == null || emergency == null) {
            return null;
        }

        // Use the method defined in the Reporter model class.
        Emergency reportedEmergency = reporter.reportEmergency(emergency);

        // Register the emergency in the system.
        return emergencyService.reportEmergency(reportedEmergency);
    }
}
