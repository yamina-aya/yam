package com.yaminaaya.crowdfunding.blockchain;

import com.yaminaaya.crowdfunding.util.InputValidator;
import com.yaminaaya.crowdfunding.util.ConfigPropertyLoader;

import jakarta.servlet.ServletContext;

public final class AdminChainConfig {
    private final String rpcUrl;
    private final String contractAddress;
    private final String ownerPrivateKey;

    private AdminChainConfig(String rpcUrl, String contractAddress, String ownerPrivateKey) {
        this.rpcUrl = rpcUrl;
        this.contractAddress = contractAddress;
        this.ownerPrivateKey = ownerPrivateKey;
    }

    public static AdminChainConfig from(ServletContext context) {
        String rpcUrl = firstNonBlank(System.getenv("ADMIN_CHAIN_RPC_URL"),
                ConfigPropertyLoader.getProperty("admin.chain.rpc_url"),
                context != null ? context.getInitParameter("adminChainRpcUrl") : null);
        String contractAddress = firstNonBlank(System.getenv("ADMIN_CHAIN_CONTRACT_ADDRESS"),
                ConfigPropertyLoader.getProperty("admin.chain.contract_address"),
                context != null ? context.getInitParameter("adminChainContractAddress") : null);
        String ownerPrivateKey = firstNonBlank(System.getenv("ADMIN_CHAIN_PRIVATE_KEY"),
                ConfigPropertyLoader.getProperty("admin.chain.private_key"),
                context != null ? context.getInitParameter("adminChainPrivateKey") : null);
        return new AdminChainConfig(normalizeRpcUrl(rpcUrl), normalizeAddress(contractAddress), normalizePrivateKey(ownerPrivateKey));
    }

    public static AdminChainConfig fromEnv() {
        return from(null);
    }

    public boolean isConfiguredForAuth() {
        return !InputValidator.isBlank(rpcUrl) && !InputValidator.isBlank(contractAddress);
    }

    public boolean isConfiguredForUpdates() {
        return isConfiguredForAuth() && !InputValidator.isBlank(ownerPrivateKey);
    }

    public String getRpcUrl() {
        return rpcUrl;
    }

    public String getContractAddress() {
        return contractAddress;
    }

    public String getOwnerPrivateKey() {
        return ownerPrivateKey;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (!InputValidator.isBlank(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private static String normalizeRpcUrl(String rpcUrl) {
        return InputValidator.isBlank(rpcUrl) ? null : rpcUrl.trim();
    }

    private static String normalizeAddress(String address) {
        if (InputValidator.isBlank(address)) {
            return null;
        }
        String trimmed = address.trim();
        return trimmed.startsWith("0x") ? trimmed : "0x" + trimmed;
    }

    private static String normalizePrivateKey(String privateKey) {
        if (InputValidator.isBlank(privateKey)) {
            return null;
        }
        String trimmed = privateKey.trim();
        return trimmed.startsWith("0x") ? trimmed.substring(2) : trimmed;
    }
}
