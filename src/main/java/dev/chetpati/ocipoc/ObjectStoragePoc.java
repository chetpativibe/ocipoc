package dev.chetpati.ocipoc;

import com.oracle.bmc.ConfigFileReader;
import com.oracle.bmc.auth.AuthenticationDetailsProvider;
import com.oracle.bmc.auth.ConfigFileAuthenticationDetailsProvider;
import dev.chetpati.common.logging.Logger;
import java.io.IOException;

/**
 * Demonstrates OCI Object Storage operations using the OCI Java SDK.
 *
 * @author chetpati
 * @since 1.0
 */
public class ObjectStoragePoc {

  AuthenticationDetailsProvider authProvider = null;

  private ObjectStoragePoc() throws IOException {
    authProvider = new ConfigFileAuthenticationDetailsProvider(ConfigFileReader.parseDefault());
    Logger.log(Logger.INFO, "Region: "
        + ((ConfigFileAuthenticationDetailsProvider) authProvider).getRegion());
  }

  /**
   * Entry point of the application.
   *
   * @param  args command-line arguments
   */
  public static void main(String[] args) {
    try {
      new ObjectStoragePoc();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

}

