package com.yaminaaya.crowdfunding.blockchain;

import java.util.logging.Logger;

import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.tuples.generated.Tuple2;

import jakarta.servlet.ServletContext;

public class AdminChainAuthService {
    private static final Logger LOGGER = Logger.getLogger(AdminChainAuthService.class.getName());

    private final AdminChainConfig config;

    public AdminChainAuthService(ServletContext context) {
        this.config = AdminChainConfig.from(context);
    }

    public boolean verifyAdmin(String username, String password) throws AdminChainException {
        if (!config.isConfiguredForAuth()) {
            throw new AdminChainException("Admin authentication is not configured.");
        }

        Web3j web3j = Web3j.build(new HttpService(config.getRpcUrl()));
        try {
            AdminAuthContract contract = AdminAuthContract.loadReadOnly(config.getContractAddress(), web3j);
            Tuple2<Bytes32, Bytes32> salts = contract.getSalts().send();
            byte[] usernameSalt = salts.getValue1().getValue();
            byte[] passwordSalt = salts.getValue2().getValue();
            byte[] usernameHash = AdminHashUtil.hashWithSalt(username, usernameSalt);
            byte[] passwordHash = AdminHashUtil.hashWithSalt(password, passwordSalt);
            return contract.verifyHashes(usernameHash, passwordHash).send();
        } catch (Exception ex) {
            LOGGER.warning("Admin authentication failed due to blockchain error: " + ex.getMessage());
            throw new AdminChainException("Admin authentication is temporarily unavailable.", ex);
        } finally {
            web3j.shutdown();
        }
    }

    public AdminChainConfig getConfig() {
        return config;
    }
}
