package com.yaminaaya.crowdfunding.blockchain;

import com.yaminaaya.crowdfunding.util.InputValidator;
import com.yaminaaya.crowdfunding.util.ConfigPropertyLoader;

import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.utils.Numeric;



import org.web3j.tx.gas.StaticGasProvider;
import java.math.BigInteger;




public final class AdminChainSetup {
    private AdminChainSetup() {
    }

    public static void main(String[] args) throws Exception {
        String username = System.getenv("ADMIN_CHAIN_USERNAME");
        if (InputValidator.isBlank(username)) {
            username = ConfigPropertyLoader.getProperty("admin.chain.username");
        }

        String password = System.getenv("ADMIN_CHAIN_PASSWORD");
        if (InputValidator.isBlank(password)) {
            password = ConfigPropertyLoader.getProperty("admin.chain.password");
        }

        if (InputValidator.isBlank(username) || InputValidator.isBlank(password)) {
            System.err.println("ADMIN_CHAIN_USERNAME and ADMIN_CHAIN_PASSWORD must be set in environment or config.properties.");
            System.exit(1);
            return;
        }

        AdminChainConfig config = AdminChainConfig.fromEnv();
        if (!config.isConfiguredForUpdates()) {
            System.err.println("ADMIN_CHAIN_RPC_URL, ADMIN_CHAIN_CONTRACT_ADDRESS, and ADMIN_CHAIN_PRIVATE_KEY must be set in environment or config.properties.");
            System.exit(1);
            return;
        }

        byte[] usernameSalt = AdminHashUtil.generateSalt();
        byte[] passwordSalt = AdminHashUtil.generateSalt();
        byte[] usernameHash = AdminHashUtil.hashWithSalt(username, usernameSalt);
        byte[] passwordHash = AdminHashUtil.hashWithSalt(password, passwordSalt);

        Web3j web3j = Web3j.build(new HttpService(config.getRpcUrl()));
        try {
            Credentials credentials = Credentials.create(config.getOwnerPrivateKey());
            
            
            
            System.out.println("Signing address: " + credentials.getAddress());
            System.out.println("Contract address: " + config.getContractAddress());
            
            
            
            
            
            
//            AdminAuthContract contract = AdminAuthContract.loadSigned(
//                    config.getContractAddress(), web3j, credentials, new DefaultGasProvider());
            
            
            
            
            
            
            
            
            BigInteger gasPrice = web3j.ethGasPrice().send().getGasPrice();
            StaticGasProvider gasProvider = new StaticGasProvider(gasPrice, BigInteger.valueOf(200_000));

            AdminAuthContract contract = AdminAuthContract.loadSigned(
                    config.getContractAddress(), web3j, credentials, gasProvider);
            
            
            
            
            
            TransactionReceipt receipt = contract.setAdminHashes(
                    usernameHash, passwordHash, usernameSalt, passwordSalt).send();
            System.out.println("Admin hashes updated. Transaction: " + receipt.getTransactionHash());
            System.out.println("Username salt: " + Numeric.toHexString(usernameSalt));
            System.out.println("Password salt: " + Numeric.toHexString(passwordSalt));
        } finally {
            web3j.shutdown();
        }
    }
}
