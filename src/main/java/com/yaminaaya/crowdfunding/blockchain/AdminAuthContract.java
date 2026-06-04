package com.yaminaaya.crowdfunding.blockchain;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tuples.generated.Tuple2;
import org.web3j.tx.Contract;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.ReadonlyTransactionManager;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.DefaultGasProvider;

public class AdminAuthContract extends Contract {
    public static final String BINARY = "0x";
    private static final String ZERO_ADDRESS = "0x0000000000000000000000000000000000000000";

    protected AdminAuthContract(String contractAddress, Web3j web3j, TransactionManager transactionManager,
                                ContractGasProvider gasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, gasProvider);
    }

    public static AdminAuthContract load(String contractAddress, Web3j web3j,
                                         TransactionManager transactionManager,
                                         ContractGasProvider gasProvider) {
        return new AdminAuthContract(contractAddress, web3j, transactionManager, gasProvider);
    }

    public static AdminAuthContract loadReadOnly(String contractAddress, Web3j web3j) {
        return new AdminAuthContract(contractAddress, web3j,
                new ReadonlyTransactionManager(web3j, ZERO_ADDRESS), new DefaultGasProvider());
    }

    public static AdminAuthContract loadSigned(String contractAddress, Web3j web3j, Credentials credentials,
                                               ContractGasProvider gasProvider) {
        return new AdminAuthContract(contractAddress, web3j,
                new RawTransactionManager(web3j, credentials), gasProvider);
    }
    
    
    
    
    
    
    
    
    
    

    @SuppressWarnings("unchecked")
    public RemoteFunctionCall<Tuple2<Bytes32, Bytes32>> getSalts() {
        final Function function = new Function(
                "getSalts",
                Collections.emptyList(),
                Arrays.asList(new TypeReference<Bytes32>() {
                }, new TypeReference<Bytes32>() {
                }));
        return new RemoteFunctionCall<>(function, () -> {
            String encodedFunction = org.web3j.abi.FunctionEncoder.encode(function);
            org.web3j.protocol.core.methods.request.Transaction transaction =
                    org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                            ZERO_ADDRESS, contractAddress, encodedFunction);
            String result = web3j.ethCall(transaction,
                    org.web3j.protocol.core.DefaultBlockParameterName.LATEST)
                    .send().getValue();
            List<org.web3j.abi.datatypes.Type> decoded =
                    org.web3j.abi.FunctionReturnDecoder.decode(result, function.getOutputParameters());
            if (decoded == null || decoded.size() < 2) {
                throw new RuntimeException("getSalts() returned unexpected results: "
                        + (decoded == null ? "null" : decoded.size() + " items"));
            }
            return new Tuple2<>((Bytes32) decoded.get(0), (Bytes32) decoded.get(1));
        });
    }
    
    
    
    
    
    
    
    
    
    

    public RemoteFunctionCall<Boolean> verifyHashes(byte[] candidateUsernameHash, byte[] candidatePasswordHash) {
        final Function function = new Function(
                "verifyHashes",
                Arrays.asList(new Bytes32(candidateUsernameHash), new Bytes32(candidatePasswordHash)),
                Arrays.asList(new TypeReference<Bool>() {
                }));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<TransactionReceipt> setAdminHashes(byte[] newUsernameHash, byte[] newPasswordHash,
                                                                 byte[] newUsernameSalt, byte[] newPasswordSalt) {
        final Function function = new Function(
                "setAdminHashes",
                Arrays.asList(new Bytes32(newUsernameHash), new Bytes32(newPasswordHash),
                        new Bytes32(newUsernameSalt), new Bytes32(newPasswordSalt)),
                Collections.emptyList());
        return executeRemoteCallTransaction(function);
    }
}
